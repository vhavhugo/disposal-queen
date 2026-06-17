# CARTel 2.0 - Disposal Queen

Software de pesagem dinâmica de caminhões em tempo real.

## Estrutura do Projeto
O projeto segue os princípios da Clean Architecture com as seguintes camadas:
- **Data**: Implementações de repositórios, API (Retrofit), Banco de Dados (Room) e MQTT.
- **Domain**: Modelos de domínio e Use Cases (Regras de negócio).
- **Presentation**: UI em Jetpack Compose e ViewModels (Hilt).

## Tecnologias
- Kotlin + Coroutines + Flow
- Jetpack Compose
- Hilt (Dependency Injection)
- Room (Local Storage)
- MQTT (Paho Client)
- Retrofit + OkHttp (Remote API)
- Timber (Logging)
- LeakCanary (Memory Leak Detection)
