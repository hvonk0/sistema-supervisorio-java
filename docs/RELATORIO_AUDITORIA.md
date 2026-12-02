# Relatório de Auditoria de Requisitos

**Sistema:** Sistema Supervisório Industrial (Sistema de Monitoramento Integrado) | **Versão:** 1.0
**Escopo:** 15 primeiros requisitos funcionais (RF-01 a RF-15)
**Padrão adotado:** IEEE 830 / ISO/IEC 25010 (critérios do AuditaReq)
**Escala:** 1 = Crítico, 2 = Ruim, 3 = Regular, 4 = Bom, 5 = Ótimo

## 1. Sumário executivo

Auditamos os 15 primeiros requisitos funcionais da ERS do sistema supervisório, usando os 8 critérios de qualidade do AuditaReq. A maioria está clara, viável e testável. As falhas encontradas ficam nos requisitos de indicadores (RF-10, RF-12, RF-13 e RF-14), que não definem fórmula, estados possíveis ou forma de exibição.

## 2. Indicadores consolidados

| Total de requisitos | Índice de conformidade | Não conformidades | Média de qualidade |
|:---:|:---:|:---:|:---:|
| 15 | 73,3% (11/15) | 2 | 4,07 / 5 |

Distribuição: **11 Conforme**, **2 Observação**, **2 Não Conforme**.

## 3. Avaliação por critério de engenharia

| Critério | Média |
|---|:---:|
| Clareza | 4,20 |
| Completude | 3,40 |
| Consistência | 4,93 |
| Rastreabilidade | 3,93 |
| Testabilidade | 3,73 |
| Viabilidade | 4,80 |
| Sem ambiguidade | 3,60 |
| Modificabilidade | 3,93 |

## 4. Detalhamento dos requisitos auditados

| ID | Título | Tipo | Cla | Com | Cons | Ras | Tes | Via | Amb | Mod | Pontuação | Status | Parecer do auditor |
|---|---|---|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|---|---|
| RF-01 | Botão de Parada de Emergência | Funcional | 5 | 4 | 5 | 4 | 4 | 5 | 4 | 4 | **4,4** | Conforme | Nenhum apontamento. |
| RF-02 | Exibição do Status do Robô | Funcional | 4 | 4 | 5 | 4 | 4 | 5 | 3 | 4 | **4,1** | Conforme | "Indicador luminoso" depende do RNF-08 para as cores. |
| RF-03 | Status do Programa | Funcional | 5 | 4 | 5 | 4 | 5 | 5 | 5 | 4 | **4,6** | Conforme | Nenhum apontamento. |
| RF-04 | Status da Comunicação | Funcional | 5 | 4 | 5 | 4 | 4 | 5 | 4 | 4 | **4,4** | Conforme | Sugere-se definir o tempo limite para considerar "Offline". |
| RF-05 | Contador de Peças Processadas | Funcional | 5 | 4 | 5 | 4 | 4 | 5 | 4 | 4 | **4,4** | Conforme | "Tempo real" é quantificado pelo RNF-03 (< 100 ms). |
| RF-06 | Medição do Tempo de Ciclo | Funcional | 4 | 3 | 4 | 4 | 4 | 5 | 4 | 3 | **3,9** | Conforme | Nenhum apontamento. |
| RF-07 | Indicador de Taxa de Acerto | Funcional | 4 | 3 | 5 | 4 | 4 | 5 | 3 | 4 | **4,0** | Conforme | Sugere-se informar a base do cálculo (turno, dia, total). |
| RF-08 | Visualização de Câmera/Vídeo | Funcional | 4 | 3 | 5 | 4 | 3 | 4 | 4 | 4 | **3,9** | Conforme | Latência coberta pelo RNF-02. |
| RF-09 | Indicador de Gravação de Vídeo | Funcional | 5 | 4 | 5 | 4 | 5 | 5 | 5 | 4 | **4,6** | Conforme | Nenhum apontamento. |
| RF-10 | Status de Processamento da Câmera | Funcional | 3 | 2 | 5 | 4 | 3 | 5 | 2 | 4 | **3,5** | Observação | Só um estado é citado ("Processando"); os demais não são listados. |
| RF-11 | Registro de Logs em Tempo Real | Funcional | 4 | 4 | 5 | 4 | 4 | 5 | 4 | 4 | **4,3** | Conforme | Persistência coberta pelo RNF-09. |
| RF-12 | Monitoramento da Eficiência (OEE) | Funcional | 4 | 3 | 5 | 4 | 3 | 4 | 3 | 4 | **3,8** | Observação | Não define de onde vêm os fatores do OEE. |
| RF-13 | Métricas de Disponibilidade Mecânica | Funcional | 3 | 2 | 5 | 4 | 2 | 4 | 2 | 4 | **3,3** | Não Conforme | Falta fórmula e período de apuração; não é testável como está. |
| RF-14 | Painel de Monitoramento de Peças | Funcional | 3 | 2 | 5 | 3 | 2 | 5 | 2 | 4 | **3,3** | Não Conforme | "Contagem **ou** distribuição" deixa duas soluções possíveis. |
| RF-15 | Navegação por Sidebar | Funcional | 5 | 5 | 5 | 4 | 5 | 5 | 5 | 4 | **4,8** | Conforme | Nenhum apontamento. |

## 5. Achados críticos e recomendações

| Requisito | Severidade | Inconformidade | Ação recomendada |
|---|---|---|---|
| RF-13 | Média | Não define como a disponibilidade é calculada nem em qual período. | Especificar: Disponibilidade = (tempo planejado − tempo parado) / tempo planejado × 100, por turno. |
| RF-14 | Média | Ambiguidade entre "contagem" e "distribuição"; forma visual não definida. | Exigir quantidade **e** percentual por cor, exibidos em gráfico de barras. |
| RF-12 | Baixa | Fatores do OEE não definidos. | Declarar OEE = Disponibilidade × Performance × Qualidade e o ciclo ideal de referência. |
| RF-10 | Baixa | Estados da visão computacional não enumerados. | Listar os estados: Desligada, Aguardando, Processando, Erro. |

> No código Java deste repositório, as recomendações acima foram adotadas como premissas de implementação (ver `README.md`).

---

| Analista de Requisitos / Auditor | Líder do Projeto / Stakeholder |
|:---:|:---:|
| Engenharia de Software | Homologação Técnica |
