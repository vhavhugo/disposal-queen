# Guia de Deploy e Instalação

## 📱 Aplicativo Android

### Requisitos de Build
- Android Studio Ladybug ou superior.
- Java 17 (JDK).
- Gradle 8.x.

### Gerando o APK de Release
1. No Android Studio, vá em **Build > Generate Signed Bundle / APK**.
2. Selecione **APK**.
3. Escolha o branch `funcionalidades` ou `main`.
4. Utilize a Keystore definida nas configurações do projeto (`cartel-release.keystore`).

## 🔧 Hardware (ESP32-S3)

### Preparação do Ambiente
1. Instale o **MicroPython** (v1.20+) no ESP32-S3.
2. Utilize o comando `mpremote` ou a IDE **Thonny** para transferir os arquivos.

### Transferência dos Drivers
Certifique-se de que os drivers `hx711.py`, `max6675.py` e `acs712.py` estão na raiz do dispositivo.

### Configuração MQTT
Altere as variáveis `SSID`, `PASSWORD` e `MQTT_SERVER` no script principal de antes de realizar o upload para a placa.

---
*Em caso de erros de conexão, verifique se o dispositivo Android e o ESP32 estão na mesma subrede IP.*
