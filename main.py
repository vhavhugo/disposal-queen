import network
import time
import json
from machine import Pin
from umqtt.simple import MQTTClient
from hx711 import HX711

# Configurações de Rede e Broker
# ATENÇÃO: O ESP32 suporta apenas redes 2.4GHz. 
# Se sua rede for "Casa 67-5G", tente conectar na versão 2.4GHz (ex: "Casa 67").
WIFI_SSID = "Casa 67" # Mude aqui para o nome da sua rede 2.4GHz
WIFI_PASS = "LuKvic5831"
MQTT_BROKER = "192.168.15.53"
MQTT_CLIENT_ID = "esp32_smartnode_vhavhugo"
MQTT_TOPIC = b"cartel/smartnode/data"

# Mapeamento de Hardware (ESP32-S3)
PIN_DT = 4
PIN_SCK = 5
PIN_VIB = 18
CALIBRATION_FACTOR = 420.5  # Fator a ser definido nos testes

class SmartNode:
    def __init__(self):
        # Inicialização dos Sensores
        self.scale = HX711(d_out=PIN_DT, pd_sck=PIN_SCK)
        self.scale.set_scale(CALIBRATION_FACTOR)
        self.vibration_sensor = Pin(PIN_VIB, Pin.IN)
        self.mqtt_client = MQTTClient(MQTT_CLIENT_ID, MQTT_BROKER)

    def connect_network(self):
        wlan = network.WLAN(network.STA_IF)
        
        # Ativa a interface ANTES de escanear ou conectar
        print("Ativando rádio Wi-Fi...")
        wlan.active(True)
        time.sleep(1) 
        
        print("Escaneando redes 2.4GHz disponíveis...")
        networks = wlan.scan()
        if not networks:
            print("AVISO: Nenhuma rede Wi-Fi encontrada. Verifique a antena do ESP32.")
        for net in networks:
            ssid = net[0].decode()
            rssi = net[3] # Força do sinal
            print("Rede encontrada: {:s} (Sinal: {:d}dBm)".format(ssid, rssi))
        
        if not wlan.isconnected():
            print("Conectando à rede:", WIFI_SSID)
            wlan.connect(WIFI_SSID, WIFI_PASS)
            
            # Timeout de 15 segundos para conexão
            attempt = 0
            while not wlan.isconnected() and attempt < 30:
                time.sleep(0.5)
                attempt += 1
                if attempt % 5 == 0:
                    print("Aguardando Wi-Fi... (tentativa", attempt, ")")
                
        if wlan.isconnected():
            print("Wi-Fi Conectado! IP:", wlan.ifconfig()[0])
        else:
            print("ERRO: Não foi possível conectar a", WIFI_SSID)
            print("DICA: Se a rede não apareceu no scan, o ESP32-S3 não está alcançando o roteador.")
            raise OSError("Falha na conexão Wi-Fi")

    def connect_mqtt(self):
        self.mqtt_client.connect()

    def read_sensors_and_publish(self):
        # Leitura bloqueada se houver vibração (1 = detectado)
        is_vibrating = self.vibration_sensor.value() == 1

        if not is_vibrating:
            weight = self.scale.read_average(times=5)

            payload = {
                "weight": round(weight, 2),
                "isVibrating": False
            }

            # Serialização e Publicação
            json_payload = json.dumps(payload)
            self.mqtt_client.publish(MQTT_TOPIC, json_payload.encode())

    def run(self):
        self.connect_network()
        self.connect_mqtt()
        while True:
            try:
                self.read_sensors_and_publish()
            except Exception as e:
                # Tratamento de exceções e reconexão em caso de falha de rede
                time.sleep(2)
            time.sleep(1)

if __name__ == "__main__":
    node = SmartNode()
    node.run()