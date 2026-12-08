# SonarQube — NotaFiscalItemService

Referência para a seção 4.4 do relatório de inspeção. Análise inicial em 05/12/2026: 46 issues, esforço estimado de 8h44min, 26 Bugs e 20 Code Smells. Evidência: [antes](NotaFiscalItemService-antes-1.jpg).

As correções do commit `4a29402` foram organizadas pelas regras da lista inicial:

| Regra | Ocorrências antes | Correção |
|---|---:|---|
| S6813 — injeção em campo | 5 | Dependências final recebidas pelo construtor |
| S3655 — Optional sem presença confirmada | 26 | orElseThrow para produto/nota e uso dos objetos locais após validação |
| S112 — exceção genérica | 10 | IllegalArgumentException para validações e IllegalStateException com causa para falhas de persistência |
| S106 — saída no console | 2 | Registro de erro por SLF4J, incluindo a exceção |
| S3776 — complexidade cognitiva | 1 | Validação simplificada e responsabilidades separadas em métodos menores |
| S1066 — if aninhado | 1 | UF e tipo da nota na mesma condição |
| S1858 — toString desnecessário | 1 | Uso direto do código CST, que já é String |

Os esforços individuais dos 46 apontamentos somam 524 minutos (8h44min): 25min de S6813, 260min de S3655, 200min de S112, 20min de S106, 12min de S3776, 5min de S1066 e 2min de S1858. A interface resume esse esforço como `1d` na captura. O total em horas representa a estimativa de correção dos apontamentos, não uma medição do tempo gasto pela equipe.

Os apontamentos de Optional se repetiam em acessos ao mesmo produto e à mesma nota. A refatoração explicita a validação, evitando interpretar as 26 ocorrências como 26 defeitos independentes.

Além da análise estática, os testes funcionais demonstraram problemas de quantidade zero/negativa, overflow, preço negativo/não finito e campos só com espaços. Esses comportamentos foram corrigidos com base nos requisitos reconstruídos. As 18 falhas da execução inicial não representam automaticamente 18 bugs distintos.

Após a refatoração: 49 testes unitários da classe, 193 testes unitários de serviços e cinco de integração aprovados; execução conjunta de 198 testes sem falhas/erros/ignorados. JaCoCo: 52/52 branches, 410/415 instruções e 87/88 linhas. PIT: 42/43 mortos, um NO_COVERAGE em buscaItensNota, sem sobreviventes. Registros: [verificação](verificacao-depois/).

## Resultado final

A [captura depois](NotaFiscalItemService-depois.png), recuperada da Figura 9 da seção 4.4.4 do relatório de inspeção, mostra **0 issues e esforço 0** para NotaFiscalItemService. O filtro está restrito à classe. A análise inicial registra 46 issues e esforço estimado de 8h44min (524 minutos).

A análise da revisão `4a29402` foi enviada em 06/12/2026 com `ANALYSIS SUCCESSFUL` e `BUILD SUCCESS` ([registro da submissão](analise-depois.txt)). O resultado final foi conferido pela captura, além do registro de upload. As seções 4.4.2–4.4.4 do [relatório de inspeção](https://docs.google.com/document/d/1g6ThHrFp_ZEq-zdRC6SmPyf9lSO61XXI3qR9TqQM0Ts/edit?tab=t.1yxrv4kn09x2) apresentam a análise dos apontamentos, os problemas não apontados pelo SonarQube e os resultados após as correções.
