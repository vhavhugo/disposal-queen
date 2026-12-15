# Referência de Comunicação - Disposal Queen

Este documento descreve as interfaces de dados e fluxos de comunicação do sistema.

## 📡 Fluxo MQTT

### Entradas (Data In)
As leituras de sensores são recebidas via MQTT no formato JSON.

| Campo | Tipo | Descrição |
| :--- | :--- | :--- |
| `weight` | Double ou null | Peso detectado pelas células de carga (kg); `null` durante vibração. |
| `temperature` | Double ou null | Temperatura do termopar MAX6675 em °C; `null` quando a leitura falha. |
| `temperatureError` | String ou null | Mensagem de erro do MAX6675, quando disponível. |
| `current` | Double ou null | Corrente contínua medida pelo ACS712 de 30 A (A); `null` quando a leitura falha. |
| `currentError` | String ou null | Mensagem de erro do ACS712, quando disponível. |
| `isVibrating` | Boolean | Vibração detectada pelo SW-420 (nível alto ou dois ou mais pulsos entre leituras). |

### Saídas (Commands Out)
Comandos enviados pelo Dashboard para controle do hardware.

- **Comando Zero:**
  - `Action`: Zera a balança.
  - `Payload`: `{"command": "zero", "truckId": "string"}`

## 🌐 Endpoints REST (Retrofit)

O sistema está preparado para integração com APIs de gerenciamento centralizado através das configurações em `NetworkModule.kt`.

- **Base URL:** Definida em tempo de build via `BuildConfig`.
- **Autenticação:** Baseada em Tokens JWT gerados pelo `AuthManager`.

---
*Para detalhes sobre a implementação do cliente MQTT, consulte `MqttClient.kt`.*
