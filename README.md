# Disposal Queen - Sistema de Monitoramento de Pesagem Dinâmica IoT

O **Disposal Queen** é uma solução avançada de IoT (Internet of Things) projetada para a monitoração e gestão de pesagem dinâmica de caminhões em tempo real. O ecossistema integra hardware dedicado (Smart Nodes baseados em ESP32-S3) e uma aplicação móvel nativa de alta performance para fornecer telemetria precisa e imediata.

---

## 📌 Contexto Acadêmico e Pesquisa (ABNT NBR 14724)

### 🏷️ TÍTULO
**PESAGEM DINÂMICA DE RESÍDUOS NO PONTO DE COLETA: SISTEMA IOT PARA TARIFAÇÃO JUSTA E INCENTIVO À ECONOMIA CIRCULAR**

### ❓ PROBLEMA DE PESQUISA
Como desenvolver um sistema de medição baseado em protótipo de célula de carga, integrado a uma arquitetura IoT, com incerteza controlada e disponível para faturamento imediato no ponto de coleta, transformando o serviço da Disposal Queen em um modelo pay-as-you-throw (pague conforme descarta) com baixo custo operacional, tendo o Canadá como referência de sustentabilidade da Indústria 5.0 para o Brasil?

### 🎯 OBJETIVO GERAL
Projetar, implementar e validar um protótipo funcional de um Smart Node para contentores de resíduos, utilizando um protótipo de célula de carga gerido por um sistema embarcado. O sistema deve prover o peso estimado em tempo real para cobrança imediata via aplicativo móvel nativo, mitigando os altos custos das balanças convencionais embarcadas e impulsionando a Economia Circular no mercado nacional, guiado pela realidade operacional canadense e a preceitos da Indústria 5.0.

### 📋 OBJETIVOS ESPECÍFICOS
1. **Projetar o hardware embarcado IoT integrando células de carga dimensionadas para a aquisição exata da deformação mecânica (massa de resíduos).**
2. **Desenvolver o software do sistema embarcado para o condicionamento dos dados físicos e transmissão em rede.**
3. **Implementar um aplicativo móvel nativo em linguagem Kotlin (Disposal Queen) para a interface do usuário, contemplando fluxo de navegação (NavGraph), painel em tempo real (Dashboard) e histórico de coletas (History).**
4. **Validar o ecossistema IoT em testes de bancada e campo simulado, mensurando a precisão metrológica, a latência de comunicação (target < 1s) e a conformidade do aplicativo com a ISO/IEC 25010 (Qualidade de Sistemas e Produtos de Software).**

---

### 🔍 Estratégia de Pesquisa (String de Busca)
`("Pay-As-You-Throw" OR PAYT) AND ("Internet of Things" OR IoT OR "smart bin" OR "smart waste") AND "waste management" OR ("load cell" OR "weight sensor" OR "dynamic weighing") AND ("smart waste" OR "smart bin" OR "waste collection") AND (IoT OR MQTT) OR ("Pay-As-You-Throw" OR PAYT) AND "circular economy" AND "Industry 5.0" OR MQTT AND IoT AND "real-time monitoring" AND ("mobile application" OR Android)`

---

## 📚 Fundamentação Teórica e Estado da Arte

A pesquisa bibliográfica para o projeto **Disposal Queen** converge em três frentes principais: arquiteturas IoT, sensoriamento dinâmico e o modelo PAYT vinculado à economia circular.

### 1. Arquiteturas IoT e Gestão de Resíduos
A literatura estabelece que sistemas IoT para gestão de resíduos utilizam sensores em tempo real para otimizar a logística operacional.
- **Eficiência Logística:** Substituição de coletas fixas por rotas dinâmicas baseadas no estado real dos contentores, reduzindo custos e emissões (Addas, 2024; Pardini, 2020).
- **Resultados Operacionais:** Estudos indicam melhorias de até 32% nas rotas e 29% de redução em consumo de combustível através do monitoramento IIoT (Addas, 2024).

### 2. Sensoriamento e Aplicações Móveis
O monitoramento de massa através de células de carga, aliado ao protocolo MQTT e interfaces Android, representa a camada prática para visualização e tomada de decisão imediata.
- **Tecnologias de Leitura:** A combinação de células de carga com sensores de apoio permite medir volume e peso com precisão industrial (Hussain, 2024; Mohammad, 2025).
- **Interface em Tempo Real:** Apps nativos são cruciais para alertas e acionamento operacional quando limiares críticos de descarte são atingidos (Rani, 2021).

### 3. PAYT (Pay-As-You-Throw) e Economia Circular
Integrar tarifação por descarte com rastreamento digital aumenta a transparência e incentiva a economia circular.
- **Rastreabilidade:** O modelo PAYT favorece a prevenção e a separação na fonte, alinhando o comportamento do usuário ao custo real do serviço (Mateev, 2025; Shan, 2024).
- **Impacto Comportamental:** Embora a tecnologia facilite o monitoramento, o sucesso do PAYT depende do desenho institucional e da adesão social para promover a reciclagem efetiva (Taleb, 2021; Vesmaș, 2026).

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

## 📐 Guia de Montagem de Hardware

Esta seção detalha a pinagem e as conexões físicas entre o **ESP32-S3** e os módulos periféricos.

### Diagrama Esquemático Central
```text
=================================================================
|                       ESP32-S3 BOARD                          |
=================================================================
       |                                                 |
[3.3V] |---+---> VCC (HX711 - Peso)                      |
       |   +---> VCC (MAX6675 - Temperatura)             |
       |   +---> VCC (SW-420 - Vibração)                 |
       |                                                 |
  [5V] |-------> VCC (ACS712 - Corrente) *               |
       |                                                 |
 [GND] |---+---> GND (HX711)                             |
       |   +---> GND (MAX6675)                           |
       |   +---> GND (SW-420)                            |
       |   +---> GND (ACS712)                            |
       |   +---> GND (Divisor de Tensão do ACS712)       |
       |                                                 |
[IO 4] |<------- DOUT (HX711)                            |
[IO 5] |-------> SCK  (HX711)                            |
       |                                                 |
[IO14] |-------> SCK  (MAX6675 - SPI)                    |
[IO15] |-------> CS   (MAX6675 - SPI)                    |
[IO12] |<------- SO   (MAX6675 - SPI)                    |
       |                                                 |
[IO18] |<------- DO   (SW-420 - Sinal Digital)           |
       |                                                 |
[IO 1] |<------- OUT  (ACS712) *** VIA DIVISOR TENSÃO ***|
=================================================================
```

### Instruções de Montagem Passo a Passo

#### 1. Barramento de Alimentação (Power)
O ESP32-S3 opera com nível lógico de 3.3V, porém alguns periféricos exigem 5V.
- Conecte o pino **3V3** do ESP32 à linha positiva da protoboard dedicada aos sensores de baixo consumo.
- Conecte o pino **5V (ou VIN)** à linha positiva dedicada ao sensor ACS712.
- Unifique todos os pinos **GND** em um barramento comum de aterramento.

#### 2. Módulo de Pesagem (HX711 + Células de Carga)
As células de carga de 3 fios (50kg) operam em meia ponte de Wheatstone. Para formar uma ponte completa:
- Una os fios **brancos** de ambas as células.
- Una os fios **pretos** de ambas as células.
- Ligue o fio **vermelho** da Célula 1 ao pino **E+** e o fio **vermelho** da Célula 2 ao pino **E-** do HX711.
- Os fios brancos e pretos unidos conectam-se em **A+** e **A-**, respectivamente.

#### 3. Módulo de Temperatura (MAX6675)
Utiliza interface SPI para comunicação digital:
- Conecte o termopar tipo K (observando a polaridade: Vermelho no **+** e Azul no **-**).
- Interface SPI: **SCK** -> GPIO 14, **CS** -> GPIO 15, **SO** -> GPIO 12.

#### 4. Sensor de Vibração (SW-420)
Sensor de saída digital binária:
- Conecte a saída **DO** ao GPIO 18.
- **Dica:** Utilize o potenciômetro on-board para ajustar o threshold de sensibilidade.
- O firmware conta os pulsos do sensor: nível alto ou dois ou mais pulsos entre leituras indicam vibração (`VIBRATION_MIN_PULSES` em `main.py`). Durante a vibração, o peso não é enviado.

#### 5. Sensor de Corrente (ACS712) - Alerta de Segurança
> [!CAUTION]
> **O ACS712 opera com 5V**, mas sua saída analógica pode queimar o ESP32-S3 (limite de 3.3V).
- Alimente o sensor com **5V**.
- Utilize obrigatoriamente um **divisor de tensão** com dois resistores de **10 kΩ** (marrom-preto-laranja): um entre o pino **OUT** e o ponto central, e outro entre o ponto central e o **GND** (máximo de 2,5 V no pino). Não use resistores de 10 Ω, que sobrecarregam a saída do sensor.
- Conecte o ponto central do divisor ao **GPIO 1** (ADC1). No ESP32-S3, o GPIO 34 não tem ADC; use um pino entre GPIO 1 e GPIO 10.
- O firmware considera o modelo de **30 A** (66 mV/A) e mede o zero ao ligar: energize o ESP32 com a carga monitorada **sem corrente**. Se o modelo, o pino ou os resistores mudarem, ajuste as constantes em `main.py`.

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
mpremote cp max6675.py :
mpremote cp acs712.py :
```

### 2. Gerenciamento via Interface Gráfica (Opcional)
Para desenvolvedores que preferem uma interface visual ao terminal, recomenda-se a utilização da **IDE Thonny** no macOS. Ela simplifica o gerenciamento de arquivos, permitindo salvar os scripts `.py` e as bibliotecas diretamente no dispositivo com facilidade.

---

## 💻 Implementação do Firmware (ESP32-S3)

O firmware está em [`main.py`](main.py), com os drivers [`hx711.py`](hx711.py),
[`max6675.py`](max6675.py) e [`acs712.py`](acs712.py). Temperatura, corrente e
vibração são leituras reais dos sensores auxiliares; falhas são exibidas no app
como leitura indisponível. Veja o formato dos dados em [Integração MQTT](docs/MQTT_INTEGRATION.md).

---

## 🚀 Execução e Testes

Para iniciar o Smart Node e começar a enviar dados para o aplicativo, utilize o comando abaixo no seu terminal:

```bash
# Executa o código MicroPython diretamente no ESP32-S3
python3 -m mpremote cp max6675.py :max6675.py
python3 -m mpremote cp acs712.py :acs712.py
python3 -m mpremote run main.py
```

---
*Desenvolvido por Disposal Queen Engineering Team.*
