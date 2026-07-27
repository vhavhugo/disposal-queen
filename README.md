# Disposal Queen - Sistema de Monitoramento de Pesagem Dinâmica IoT

O **Disposal Queen** é uma solução avançada de IoT (Internet of Things) projetada para a monitoração e gestão de pesagem dinâmica de caminhões em tempo real. O ecossistema integra hardware dedicado (Smart Nodes baseados em ESP32-S3) e uma aplicação móvel nativa de alta performance para fornecer telemetria precisa e imediata.

---

## 🏗️ Arquitetura do Software

O aplicativo Android foi desenvolvido seguindo os rigorosos princípios da **Clean Architecture**, garantindo manutenibilidade, testabilidade e escalabilidade:

*   **Camada de Apresentação (Presentation):** Implementada com **Jetpack Compose**, utiliza o padrão **MVVM (Model-View-ViewModel)** e **Hilt** para Injeção de Dependências.
*   **Camada de Domínio (Domain):** Contém a lógica de negócio pura, incluindo Modelos de Domínio e Casos de Uso (*Use Cases*), independente de bibliotecas externas.
*   **Camada de Dados (Data):** Gerencia a persistência local com **Room**, preferências com **DataStore** e a comunicação em tempo real via **MQTT** e **Retrofit**.

---

## 🚀 Tecnologias e Frameworks

*   **Linguagem:** Kotlin + Coroutines & Flow para operações assíncronas e reativas.
*   **UI:** Jetpack Compose (Design declarativo moderno).
*   **Injeção de Dependência:** Google Hilt.
*   **Comunicação IoT:** Protocolo MQTT (Paho Client) para baixa latência.
*   **Backend & Auth:** Firebase Authentication & Firestore integration.
*   **Log & Diagnóstico:** Timber para logs e LeakCanary para detecção de vazamentos de memória.

---

## 🔌 Integração de Hardware (Smart Node)

O sistema foi projetado para operar com o módulo **ESP32-S3**, atuando como um nó inteligente que processa dados de múltiplos sensores industriais:

### Sensores Suportados:
1.  **Células de Carga (50kg x2):** Amplificadas via módulo **HX711**, fornecendo pesagem bruta, tara e peso líquido.
2.  **Monitoramento Térmico:** Módulo **MAX6675** com Termopar Tipo K para telemetria de temperatura do equipamento.
3.  **Gestão de Vibração:** Sensor **SW-420**, utilizado para filtragem de ruído e garantia de estabilidade na pesagem dinâmica.
4.  **Monitoramento de Corrente:** Sensor **ACS712 (30A)** para proteção e diagnóstico de consumo elétrico do nó.

---

## 📡 Comunicação e Fluxo de Dados

A escolha do protocolo **MQTT** fundamenta-se na necessidade de comunicação bidirecional de ultra-baixa latência e alta eficiência energética, características cruciais para dispositivos IoT em ambientes industriais.

### Dashboard em Tempo Real
A tela principal do aplicativo fornece um painel de controle completo:
*   **Status de Conexão:** Monitoramento contínuo da saúde do nó inteligente.
*   **Métricas de Pesagem:** Visualização de Peso Bruto, Tara e Peso Líquido.
*   **Telemetria Avançada:** Indicadores de temperatura, corrente elétrica e alertas de vibração excessiva.
*   **Comandos Remotos:** Funcionalidade de "Zerar Balança" enviada diretamente para o hardware.

---

## 🛠️ Guia de Instalação e Configuração (ESP32-S3)

Para o correto funcionamento do Smart Node, é necessário configurar o ambiente MicroPython e instalar as dependências de hardware.

### 1. Instalação de Bibliotecas via `mpremote`
Utilize o utilitário `mpremote` no terminal para instalar o cliente MQTT oficial e transferir os drivers dos sensores para a memória flash da placa:

```bash
# Instalação do pacote MQTT oficial
mpremote mip install umqtt.simple

# Transferência dos drivers de hardware para a raiz do ESP32 (:)
mpremote cp hx711.py :
mpremote cp umax6675.py :
```

### 2. Gerenciamento via Interface Gráfica (Opcional)
Para desenvolvedores que preferem uma interface visual ao terminal, recomenda-se a utilização da **IDE Thonny** no macOS. Ela simplifica o gerenciamento de arquivos, permitindo salvar os scripts `.py` e as bibliotecas diretamente no dispositivo com facilidade.

---

## 💻 Implementação do Firmware (ESP32-S3)

Abaixo, encontra-se a implementação em MicroPython para o Smart Node, responsável pela coleta e publicação dos dados via broker MQTT.

```python
import network
import time
import json
from umqtt.simple import MQTTClient
from machine import Pin, SPI, ADC
from hx711 import HX711
import umax6675

# --- Configurações de Rede e Broker ---
SSID = "SUA_REDE_WIFI"
PASSWORD = "SUA_SENHA"
MQTT_SERVER = "IP_DO_BROKER"
CLIENT_ID = "esp32s3_smartnode"
TOPIC = b"cartel/smartnode/data"

# --- Inicialização de Hardware ---
scale = HX711(d_out=4, pd_sck=5)
scale.set_scale(420.5)

spi = SPI(1, baudrate=1000000, polarity=0, phase=0, sck=Pin(14), miso=Pin(12))
cs = Pin(15, Pin.OUT)
thermocouple = umax6675.MAX6675(spi, cs)

vibration_sensor = Pin(18, Pin.IN)
adc = ADC(Pin(34))

def connect_wifi():
    wlan = network.WLAN(network.STA_IF)
    wlan.active(True)
    wlan.connect(SSID, PASSWORD)
    while not wlan.isconnected():
        time.sleep(0.5)

def main():
    connect_wifi()
    client = MQTTClient(CLIENT_ID, MQTT_SERVER)
    client.connect()
    
    while True:
        try:
            # Coleta de métricas
            weight = scale.read_average(times=5)
            temp = thermocouple.read()
            vibration = vibration_sensor.value()
            
            # Publicação apenas em estado de estabilidade (baixa vibração)
            if vibration == 0:
                payload = {
                    "weight": weight,
                    "temperature": temp,
                    "isVibrating": False
                }
                client.publish(TOPIC, json.dumps(payload).encode())
        except Exception as e:
            time.sleep(3)
            main()
        time.sleep(1)

if __name__ == "__main__":
    main()
```

---
*Desenvolvido por Disposal Queen Engineering Team.*
