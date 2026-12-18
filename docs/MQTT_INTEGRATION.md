# Integração MQTT - Smart Node

O sistema utiliza o protocolo MQTT para garantir uma comunicação de baixa latência e bidirecional entre o hardware (ESP32-S3) e o aplicativo Android.

## 📡 Protocolo e Conectividade

- **Broker Padrão:** Definido no arquivo `MqttConfig.kt`.
- **Porta:** 1883 (TCP).
- **Protocolo:** MQTT v3.1.1.

## 📝 Tópicos

### 1. Telemetria (ESP32 -> Android)
- **Tópico:** `cartel/smartnode/data`
- **Descrição:** O Smart Node publica a telemetria a cada 1,5 s aproximadamente, inclusive durante vibração.
- **Estrutura do Payload (JSON):**
```json
{
  "weight": 1250.5,
  "temperature": 25.8,
  "temperatureError": null,
  "current": 12.4,
  "currentError": null,
  "isVibrating": false
}
```

O MAX6675 transmite a temperatura do termopar em °C. Se a leitura falhar,
`temperature` é `null` e `temperatureError` descreve o erro. A detecção de termopar
aberto não garante a detecção de todos os defeitos de alimentação ou fiação SPI.
O sensor é auxiliar; não há compensação térmica ou limites de alerta implementados.

O ACS712 (modelo de 30 A, saída no GPIO 1 via divisor de dois resistores de 10 kΩ) transmite a
corrente contínua em ampères. O zero é medido ao ligar o ESP32, que deve ser
energizado com a carga sem corrente. Valor negativo indica corrente no sentido
inverso. Se o zero estiver fora de 2,0–3,0 V ou a leitura exceder a faixa do
sensor, `current` é `null` e `currentError` descreve o erro; após corrigir a
ligação, reinicie o ESP32 para refazer o zero.

O SW-420 indica vibração quando seu sinal está em nível alto ou quando ocorrem
dois ou mais pulsos entre leituras. Nesse caso, `isVibrating` é `true` e `weight`
é `null`, pois a pesagem não é confiável; o app mostra `--` e desabilita o zero.

O app mostra `--` para leituras ausentes e descarta toda a telemetria quando o
MQTT desconecta ou após aproximadamente cinco segundos sem mensagens.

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
