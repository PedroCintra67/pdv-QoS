# SonarQube — NotaFiscalItemService

Referência para a seção 4.4 do relatório de inspeção. Análise inicial em 05/12/2026: 46 issues, esforço exibido 1d, 26 Bugs e 20 Code Smells. Evidência: [antes](NotaFiscalItemService-antes-1.jpg).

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

Os apontamentos de Optional se repetiam em acessos ao mesmo produto e à mesma nota. A refatoração explicita a validação, evitando interpretar as 26 ocorrências como 26 defeitos independentes.

Além da análise estática, os testes funcionais demonstraram problemas de quantidade zero/negativa, overflow, preço negativo/não finito e campos só com espaços. Esses comportamentos foram corrigidos no node 4 com base nos requisitos reconstruídos. As 18 falhas da execução inicial não representam automaticamente 18 bugs distintos.

Após a refatoração: 49 testes unitários da classe, 193 testes unitários de serviços e cinco de integração aprovados; execução conjunta de 198 testes sem falhas/erros/ignorados. JaCoCo: 52/52 branches, 410/415 instruções e 87/88 linhas. PIT: 42/43 mortos, um NO_COVERAGE em buscaItensNota, sem sobreviventes. Registros: [verificação](verificacao-node7/).

Os rascunhos de 4.4.2 e 4.4.3 estão na Draft Area de random_qualid_trab_pdv.txt. A seção 4.4.4 e a contagem final dependem do processamento da análise posterior às correções; não foi atribuído resultado antecipado.

A contagem final de issues/esforço e a captura posterior aguardam conferência de Gabriel na sessão autenticada do Sonar. A inspeção permanece em aberto até essa conferência.

A análise da revisão `4a29402` foi enviada em 06/12/2026 com `ANALYSIS SUCCESSFUL` e `BUILD SUCCESS` ([registro da submissão](analise-node7.txt)). A contagem final e a captura continuam pendentes de conferência na sessão autenticada do Sonar; a submissão não foi tratada como prova de zero issues.
