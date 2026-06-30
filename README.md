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

Por que o MQTT foi escolhido (e é muito adequado)
Ao analisar os ficheiros, vemos que a aplicação utiliza o MqttClientImpl para interagir com dispositivos, provavelmente balanças inteligentes ou sensores de peso (WeightReading).

Baixa Latência: O MQTT é excelente para enviar pequenas quantidades de dados (como o peso atualizado) quase instantaneamente.

Eficiência Energética: Sensores de resíduos (IoT) muitas vezes operam com bateria ou conexões instáveis. O MQTT mantém uma ligação aberta e leve, consumindo muito menos energia que uma chamada HTTP tradicional (REST).

Bidirecionalidade: O seu código tem um ZeroTruckUseCase. Isso significa que a aplicação não só lê dados, mas também envia comandos para o hardware. O MQTT faz isso nativamente de forma muito simples.

Existe algum "melhor"?
Não existe um protocolo "melhor" absoluto, apenas protocolos mais adequados a cenários específicos:

Para o seu caso (IoT de Hardware/Balanças): O MQTT é o padrão de ouro. Mudar para outro protocolo traria mais complexidade sem ganhos reais de performance.

Se precisasse de comunicação de ultra-alta velocidade entre servidores: O gRPC seria superior, pois usa Protocol Buffers para uma serialização muito mais rápida que o JSON que o MQTT costuma transportar. Porém, é um exagero para uma app Android que lê sensores.

Se tivesse problemas graves de instabilidade de rede: O CoAP (mencionado anteriormente) poderia ser mais resiliente, pois funciona sobre UDP (que não exige uma ligação constante), mas é muito mais difícil de implementar e encontrar brokers compatíveis.

Veredito para o disposal-queen
No contexto deste projeto, não existe uma alternativa superior.

A arquitetura que encontrei no código — utilizando MqttClient injetado via Hilt — está bem estruturada. O MQTT garante que, enquanto o camião ou a balança estiverem online, a sua aplicação terá os dados de peso atualizados sem atrasos significativos, o que é o comportamento esperado para este tipo de software industrial.

Recomendação: Mantenha o MQTT. Se sentir que a aplicação está a falhar, o problema provavelmente não será o protocolo, mas sim a configuração da Qualidade de Serviço (QoS) nas suas mensagens MQTT (garantindo se a mensagem deve ser entregue exatamente uma vez ou apenas enviada sem confirmação).

# DashboardScreen.kt
Status de Conexão: No topo, a etiqueta "Smart Node Offline" indica que a aplicação não está a conseguir comunicar com o hardware da balança. O indicador "ERROR" no canto superior direito reforça que existe uma falha de comunicação ativa.

Painéis de Leitura:

Peso Bruto: Mostra o peso total sobre a balança. Atualmente está a marcar 0.0 kg.

Tara: Exibe o peso do recipiente ou embalagem que deve ser subtraído do peso bruto. Atualmente em 0.0 kg.

PESO LÍQUIDO ATUAL: É o cálculo automático do peso real da carga, subtraindo a Tara do Peso Bruto. Atualmente em 0.0 kg.

Botão de Ação: O botão "ZERAR BALANÇA" serve para enviar um comando ao sistema para definir o peso atual como zero (função de tara), permitindo que o utilizador inicie uma medição ignorando o peso de um recipiente vazio que esteja sobre a balança.

Resumo: O app está operacional, mas o dispositivo IoT (a balança) está desconectado, o que impede a leitura de qualquer dado de pesagem no momento.