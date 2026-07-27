# Referência de Comunicação - Disposal Queen

Este documento descreve as interfaces de dados e fluxos de comunicação do sistema.

## 📡 Fluxo MQTT

### Entradas (Data In)
As leituras de sensores são recebidas via MQTT no formato JSON.

| Campo | Tipo | Descrição |
| :--- | :--- | :--- |
| `weight` | Double | Peso detectado pelas células de carga (kg). |
| `temperature` | Double | Temperatura do sensor termopar (°C). |
| `current` | Double | Consumo elétrico detectado pelo ACS712 (A). |
| `isVibrating` | Boolean | Estado de vibração do chassi. |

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
