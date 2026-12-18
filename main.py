# noinspection PyUnresolvedReferences,PyPackageRequirements
import network
# noinspection PyUnresolvedReferences,PyPackageRequirements
import time
# noinspection PyUnresolvedReferences,PyPackageRequirements
import json
# noinspection PyUnresolvedReferences,PyPackageRequirements
from machine import Pin, reset
# noinspection PyUnresolvedReferences,PyPackageRequirements
from umqtt.simple import MQTTClient
from hx711 import HX711
from max6675 import MAX6675
from acs712 import ACS712

# Configurações de Rede e Broker
WIFI_SSID = "Casa 67"
WIFI_PASS = "LuKvic5831"
MQTT_BROKER = "broker.emqx.io"
MQTT_CLIENT_ID = "esp32_smartnode_dq_final"
MQTT_TOPIC_PUB = b"cartel/smartnode/data"
MQTT_TOPIC_SUB = b"cartel/weight/commands"

# Mapeamento de Hardware (ESP32-S3)
PIN_DT = 4
PIN_SCK = 5
PIN_VIB = 18
PIN_TEMP_SCK = 14
PIN_TEMP_CS = 15
PIN_TEMP_SO = 12
PIN_CURRENT = 1  # ADC1; o GPIO 34 não tem ADC no ESP32-S3
CALIBRATION_FACTOR = 420.5
ACS712_SENSITIVITY = 0.066  # V/A, modelo de 30 A
ACS712_RATED_CURRENT = 30
CURRENT_DIVIDER_RATIO = 10 / (10 + 10)  # dois resistores de 10 kΩ: OUT-ponto central e ponto central-GND
VIBRATION_MIN_PULSES = 2


class SmartNode:
    def __init__(self):
        print("Iniciando hardware...")
        self.scale = HX711(d_out=PIN_DT, pd_sck=PIN_SCK)
        self.scale.set_scale(CALIBRATION_FACTOR)
        # Tara automática ao ligar
        print("Tarando balança... remova o peso.")
        self.scale.tare()

        self.vibration_sensor = Pin(PIN_VIB, Pin.IN)
        self.vibration_pulses = 0
        self.vibration_sensor.irq(trigger=Pin.IRQ_RISING, handler=self.count_vibration)
        self.temperature_sensor = MAX6675(PIN_TEMP_SCK, PIN_TEMP_CS, PIN_TEMP_SO)

        # Zero automático do ACS712 ao ligar: a carga monitorada deve estar sem corrente
        self.current_sensor = None
        self.current_error = None
        try:
            sensor = ACS712(PIN_CURRENT, ACS712_SENSITIVITY, CURRENT_DIVIDER_RATIO, ACS712_RATED_CURRENT)
            sensor.calibrate_zero()
            self.current_sensor = sensor
        except OSError as error:
            self.current_error = str(error)
            print("Erro no sensor de corrente:", error)

        self.mqtt_client = MQTTClient(MQTT_CLIENT_ID, MQTT_BROKER, keepalive=60)
        self.mqtt_client.set_callback(self.on_message)

    def count_vibration(self, _pin):
        self.vibration_pulses += 1

    def vibration_detected(self):
        pulses = self.vibration_pulses
        self.vibration_pulses = 0
        return self.vibration_sensor.value() == 1 or pulses >= VIBRATION_MIN_PULSES

    def read_temperature(self):
        try:
            return self.temperature_sensor.read(), None
        except OSError as error:
            print("Erro no sensor de temperatura:", error)
            return None, str(error)

    def read_current(self):
        if self.current_sensor is None:
            return None, self.current_error
        try:
            return round(self.current_sensor.read(), 2), None
        except OSError as error:
            print("Erro no sensor de corrente:", error)
            return None, str(error)

    def read_telemetry(self):
        is_vibrating = self.vibration_detected()
        weight = None
        if not is_vibrating:
            weight = round(self.scale.get_units(5), 2)
            if self.vibration_detected():
                is_vibrating = True
                weight = None
        temperature, temperature_error = self.read_temperature()
        current, current_error = self.read_current()
        return {
            "weight": weight,
            "isVibrating": is_vibrating,
            "temperature": temperature,
            "temperatureError": temperature_error,
            "current": current,
            "currentError": current_error,
        }

    def on_message(self, topic, msg):
        print("Comando recebido:", msg)
        try:
            data = json.loads(msg)
            if data.get("command") == "zero":
                print("Executando TARA (Zerar)...")
                self.scale.tare()
        except Exception as e:
            print("Erro ao processar comando JSON:", e)

    def connect_network(self):
        wlan = network.WLAN(network.STA_IF)
        wlan.active(True)
        if not wlan.isconnected():
            print("Conectando Wi-Fi...")
            wlan.connect(WIFI_SSID, WIFI_PASS)
            for _ in range(20):
                if wlan.isconnected():
                    break
                time.sleep(1)
        print("Wi-Fi OK:", wlan.ifconfig()[0])

    def run(self):
        self.connect_network()
        try:
            self.mqtt_client.connect()
            self.mqtt_client.subscribe(MQTT_TOPIC_SUB)
            print("Conectado e ouvindo comandos!")

            while True:
                # Verifica se há comandos de TARA vindos do App
                self.mqtt_client.check_msg()

                payload = self.read_telemetry()
                self.mqtt_client.publish(MQTT_TOPIC_PUB, json.dumps(payload).encode())
                if payload["isVibrating"]:
                    print("Vibração detectada; peso não enviado")
                else:
                    print("Peso enviado:", payload["weight"], "kg")

                time.sleep(1)
        except Exception as e:
            print("Erro crítico:", e)
            time.sleep(5)
            reset()


if __name__ == "__main__":
    node = SmartNode()
    node.run()
