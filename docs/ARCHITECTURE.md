# Arquitetura do Sistema - Disposal Queen

O projeto **Disposal Queen** foi concebido sob os princípios da **Clean Architecture**, visando uma separação clara de responsabilidades, facilidade de manutenção e independência de frameworks externos na lógica de negócio.

## 🏗️ Camadas do Sistema

### 1. Camada de Domínio (Domain)
A camada mais interna, que contém as regras de negócio puras.
- **Models:** Definições de dados fundamentais (ex: `SensorData`, `WeightReading`).
- **Use Cases:** Implementação das intenções do usuário (ex: `GetSensorDataUseCase`, `ZeroTruckUseCase`).
- **Repository Interfaces:** Contratos que definem como os dados devem ser acessados, sem detalhar a fonte.

### 2. Camada de Dados (Data)
Responsável por fornecer dados à camada de domínio através de implementações concretas.
- **Repositories:** Implementam as interfaces de domínio (ex: `SensorRepositoryImpl`).
- **Remote:** Gerencia fontes de dados externas (Retrofit para APIs REST, Paho para MQTT).
- **Local:** Persistência local utilizando **Room** (SQLite) e **DataStore**.

### 3. Camada de Apresentação (Presentation)
Responsável pela interface do usuário e interação.
- **UI:** Desenvolvida inteiramente em **Jetpack Compose** (Declarativa).
- **ViewModels:** Gerenciam o estado da UI e interagem com os Use Cases.
- **Navigation:** Define o fluxo de telas do aplicativo.

## 🛠️ Stack Tecnológica

- **Linguagem:** Kotlin
- **Injeção de Dependência:** Hilt (Dagger)
- **Operações Assíncronas:** Coroutines & Flow
- **Comunicação IoT:** MQTT (Protocolo leve para telemetria)
- **Persistência:** Room Database
- **Log:** Timber

---
*Documento atualizado em conformidade com a integração do Smart Node ESP32.*
