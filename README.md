# Disposal Queen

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

Aqui está uma explicação detalhada da estrutura e das tecnologias utilizadas na aplicação:

Plataforma e Linguagem: Trata-se de uma aplicação nativa para Android escrita inteiramente na linguagem Kotlin. O identificador da aplicação (Application ID) está definido como com.cartel.app.

Interface de Utilizador (UI): A interface gráfica é construída utilizando o Jetpack Compose, a biblioteca moderna e declarativa da Google.

Navegação e Ecrãs: O sistema de navegação já está implementado e divide-se em três ecrãs principais: Dashboard (Painel de Controlo), History (Histórico) e Settings (Definições). Atualmente, estes ecrãs estão na sua fase inicial, contendo apenas textos de marcação (placeholders).

Arquitetura e Injeção de Dependências: O projeto faz uso do Hilt para a injeção de dependências, o que é comprovado pela presença da anotação @AndroidEntryPoint na MainActivity e pelas dependências no Gradle.

Comunicação e IoT (Internet of Things): A aplicação está configurada para realizar pedidos a APIs através das bibliotecas Retrofit e OkHttp. Um detalhe muito importante é a inclusão do cliente MQTT (org.eclipse.paho.client.mqttv3). Isto sugere fortemente que a aplicação irá comunicar em tempo real com dispositivos físicos ou sensores (possivelmente equipamentos de gestão de resíduos, dado o nome "disposal").

Armazenamento de Dados Local: O projeto está preparado para guardar dados localmente no telemóvel, recorrendo ao Room (para bases de dados SQLite) e ao DataStore (para guardar preferências e pequenos dados).

Operações Assíncronas: Utiliza Coroutines do Kotlin para lidar com tarefas em segundo plano (como chamadas de rede ou à base de dados) sem bloquear a interface de utilizador.

Em resumo, é um esqueleto de aplicação Android robusto, desenhado com uma arquitetura limpa, e que parece destinado a ser um painel de controlo (Dashboard/Histórico) para monitorizar dispositivos em tempo real através do protocolo MQTT.
