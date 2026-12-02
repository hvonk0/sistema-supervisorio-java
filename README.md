# Sistema Supervisório Industrial — Algoritmos em Java

Atividade da unidade curricular **Lógica de Programação e Algoritmos**.

Este projeto tem algoritmos em Java que atendem aos **15 primeiros requisitos funcionais (RF-01 a RF-15)** da ERS do Sistema Supervisório Industrial, uma célula robótica que separa peças por cor. Ele roda no console e simula a célula com um relógio interno, então os resultados podem ser repetidos e testados.

O relatório de auditoria desses requisitos está em [`docs/RELATORIO_AUDITORIA.md`](docs/RELATORIO_AUDITORIA.md).

## Como abrir no IntelliJ IDEA

1. `File > Open...` e selecione a pasta do projeto.
2. Se o IntelliJ pedir, defina um JDK 17 ou mais novo (`File > Project Structure > Project > SDK`).
3. Use as configurações de execução que já vêm prontas (canto superior direito):
   - **Main (interativo)**: painel com menu para operar a célula.
   - **Main (demonstração)**: roda um cenário automático (`--demo`).
   - **Testes dos requisitos**: verifica todos os requisitos e mostra `[OK]` / `[FALHOU]`.

### Pelo terminal

```bash
javac -encoding UTF-8 -d out src/supervisorio/*.java test/supervisorio/*.java
java -cp out supervisorio.Main --demo
java -cp out supervisorio.TestesRequisitos
```

## Rastreabilidade: requisito → código

| ID | Requisito | Classe / método | Algoritmo |
|---|---|---|---|
| RF-01 | Botão de Parada de Emergência | `BotaoEmergencia`, `CelulaRobotica.acionarEmergencia()` | Flag de emergência que bloqueia a produção, descarta o ciclo em andamento e só é liberada por rearme manual. Botão em vermelho (RNF-04) e tempo de resposta medido (RNF-11). |
| RF-02 | Exibição do Status do Robô | `StatusRobo` | Máquina de estados (Pronto, Em execução, Parado, Emergência) com indicador colorido (RNF-08) e texto "Rampa N em execução". |
| RF-03 | Status do Programa | `StatusPrograma` | Variável booleana mostrada como "Habilitado" / "Desabilitado". |
| RF-04 | Status da Comunicação | `StatusComunicacao` | Heartbeat: fica Online se o último sinal chegou dentro do tempo limite (5 s). |
| RF-05 | Contador de Peças Processadas | `ContadorPecas.registrarPeca()` | Contador acumulador, formatado como "1.257 peças". |
| RF-06 | Medição do Tempo de Ciclo | `MedidorTempoCiclo` | Duração = fim − início; média aritmética dos ciclos em segundos por peça. |
| RF-07 | Indicador de Taxa de Acerto | `TaxaAcerto` | acertos / (acertos + erros) × 100. |
| RF-08 | Visualização de Câmera/Vídeo | `Camera.iniciarStreaming()`, `desenharQuadro()` | Streaming simulado por quadros de texto no painel "Esquemático da Célula". |
| RF-09 | Indicador de Gravação de Vídeo | `Camera.iniciarGravacao()` | Sinal "● REC" sobreposto ao quadro; só grava se estiver transmitindo. |
| RF-10 | Status de Processamento da Câmera | `Camera.StatusVisao` | Estados Desligada / Aguardando / Processando / Erro. |
| RF-11 | Registro de Logs em Tempo Real | `RegistroLogs` | Lista com inserção ordenada por horário (ordem cronológica) e timestamp `HH:mm:ss`. |
| RF-12 | Monitoramento da Eficiência (OEE) | `CalculadoraOEE.oee()` | OEE = Disponibilidade × Performance × Qualidade, com classificação. |
| RF-13 | Disponibilidade Mecânica | `CalculadoraOEE.disponibilidade()` | (tempo planejado − tempo parado) / tempo planejado × 100. |
| RF-14 | Painel de Monitoramento de Peças | `ContadorPecas.desenharPainel()` | Vetor de contadores por cor e gráfico de barras com percentuais. |
| RF-15 | Navegação por Sidebar | `MenuSidebar` | Menu lateral com "Painel Geral", "Perfil e Cadastro" e "Configurações", com validação da opção. |

`CelulaRobotica` junta todos os componentes, e `Main` monta as telas.

## Premissas adotadas (vindas da auditoria)

- **RF-04:** a célula fica Offline depois de 5 s sem sinal.
- **RF-10:** estados da visão: Desligada, Aguardando, Processando, Erro.
- **RF-12:** ciclo ideal de referência de 4,0 s (pode ser mudado em *Configurações*).
- **RF-13:** o tempo em que a célula não pode produzir (emergência, programa desabilitado ou comunicação Offline) conta como tempo parado.
- **RF-14:** o painel mostra a quantidade **e** o percentual por cor.

## Estrutura

```
sistema-supervisorio/
├── src/supervisorio/       código-fonte (um arquivo por requisito)
├── test/supervisorio/      testes dos requisitos (sem bibliotecas externas)
├── docs/                   relatório de auditoria
└── .idea/ + *.iml          configuração do projeto IntelliJ
```
