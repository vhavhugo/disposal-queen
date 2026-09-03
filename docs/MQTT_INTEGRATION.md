# Integração MQTT - Smart Node

O sistema utiliza o protocolo MQTT para garantir uma comunicação de baixa latência e bidirecional entre o hardware (ESP32-S3) e o aplicativo Android.

## 📡 Protocolo e Conectividade

- **Broker Padrão:** Definido no arquivo `MqttConfig.kt`.
- **Porta:** 1883 (TCP).
- **Protocolo:** MQTT v3.1.1.

## 📝 Tópicos

### 1. Telemetria (ESP32 -> Android)
- **Tópico:** `cartel/smartnode/data`
- **Descrição:** O Smart Node publica dados dos sensores a cada 1 segundo (se estável).
- **Estrutura do Payload (JSON):**
```json
{
  "weight": 1250.5,
  "temperature": 25.8,
  "current": 12.4,
  "isVibrating": false
}
```

### 2. Comandos (Android -> ESP32)
- **Tópico:** `cartel/weight/commands`
- **Descrição:** Utilizado para enviar comandos de controle ao hardware.
- **Comando "Zerar":** `{"command": "zero", "truckId": "ID_DO_CAMINHAO"}`

## ⚙️ Processamento de Dados no App

O processamento é realizado pela classe `MqttClientImpl.kt`, que:
1. Conecta ao Broker automaticamente ao iniciar.
2. Assina (*Subscribe*) os tópicos de telemetria.
3. Decodifica o JSON e emite os dados através de um `Kotlin SharedFlow`, permitindo que múltiplos componentes observem as mudanças em tempo real.

---
*Nota: Certifique-se de que o divisor de tensão está corretamente instalado no sensor ACS712 para evitar danos ao ESP32-S3.*
