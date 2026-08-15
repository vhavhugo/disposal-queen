import network
import time
import json
from machine import Pin
from umqtt.simple import MQTTClient
from hx711 import HX711

# Configurações de Rede e Broker
WIFI_SSID = "Casa 67"
WIFI_PASS = "LuKvic5831"
MQTT_BROKER = "192.168.15.53"
MQTT_CLIENT_ID = "esp32_smartnode_vhavhugo"
MQTT_TOPIC = b"cartel/smartnode/data"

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
        self.vibration_sensor = Pin(PIN_VIB, Pin.IN)
        self.mqtt_client = MQTTClient(MQTT_CLIENT_ID, MQTT_BROKER)

    def connect_network(self):
        wlan = network.WLAN(network.STA_IF)
        
        # RESET AGRESSIVO DO RÁDIO
        print("Resetando interface Wi-Fi...")
        wlan.active(False)
        time.sleep(2) # Espera 2 segundos reais
        wlan.active(True)
        time.sleep(2) # Espera o rádio acordar
        
        if not wlan.isconnected():
            print("Escaneando redes...")
            nets = wlan.scan()
            print("Redes encontradas:", len(nets))
            
            print("Conectando a:", WIFI_SSID)
            wlan.connect(WIFI_SSID, WIFI_PASS)
            
            # Timeout longo para evitar Internal Error
            for _ in range(30):
                if wlan.isconnected():
                    break
                print(".", end="")
                time.sleep(1)
        
        if wlan.isconnected():
            print("\nWi-Fi Conectado! IP:", wlan.ifconfig()[0])
        else:
            print("\nERRO: Wi-Fi falhou.")
            raise OSError("Wifi falhou")

    def connect_mqtt(self):
        print("Conectando ao Broker MQTT...")
        try:
            self.mqtt_client.connect()
            print("Sucesso! Broker conectado.")
        except Exception as e:
            print("Erro ao conectar no Broker:", e)
            raise e

    def run(self):
        try:
            self.connect_network()
            self.connect_mqtt()
            print("Sistema pronto. Publicando dados...")
            while True:
                is_vibrating = self.vibration_sensor.value() == 1
                if not is_vibrating:
                    weight = self.scale.read_average(times=5)
                    payload = {"weight": round(weight, 2), "isVibrating": False}
                    self.mqtt_client.publish(MQTT_TOPIC, json.dumps(payload).encode())
                    print("Dado enviado:", payload)
                time.sleep(1)
        except Exception as e:
            print("Erro crítico no loop:", e)
            time.sleep(5)
            # Tenta reiniciar o rádio se der erro
            import machine
            machine.reset()

if __name__ == "__main__":
    node = SmartNode()
    node.run()
