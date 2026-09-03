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
CALIBRATION_FACTOR = 420.5


class SmartNode:
    def __init__(self):
        print("Iniciando hardware...")
        self.scale = HX711(d_out=PIN_DT, pd_sck=PIN_SCK)
        self.scale.set_scale(CALIBRATION_FACTOR)
        # Tara automática ao ligar
        print("Tarando balança... remova o peso.")
        self.scale.tare()

        self.vibration_sensor = Pin(PIN_VIB, Pin.IN)
        self.mqtt_client = MQTTClient(MQTT_CLIENT_ID, MQTT_BROKER, keepalive=60)
        self.mqtt_client.set_callback(self.on_message)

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

                is_vibrating = self.vibration_sensor.value() == 1
                if not is_vibrating:
                    weight = self.scale.get_units(5)  # Pega o valor real com a escala
                    payload = {
                        "weight": round(weight, 2),
                        "isVibrating": False,
                        "temperature": 25.0,  # Exemplo fixo por enquanto
                        "current": 0.5
                    }
                    self.mqtt_client.publish(MQTT_TOPIC_PUB, json.dumps(payload).encode())
                    print("Peso enviado:", payload["weight"], "kg")

                time.sleep(1)
        except Exception as e:
            print("Erro crítico:", e)
            time.sleep(5)
            reset()


if __name__ == "__main__":
    node = SmartNode()
    node.run()
