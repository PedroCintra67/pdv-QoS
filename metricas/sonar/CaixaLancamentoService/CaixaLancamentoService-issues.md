# SonarQube: issues da CaixaLancamentoService

Anotações para o relatório de inspeção (#107). SonarQube Community Build 26.9, modo MQR, perfil "Sonar way". Análise "antes" em 04/12/2026 às 19:31 UTC, antes de qualquer mudança na classe.

Prints: [antes (1)](CaixaLancamentoService-antes-1.png), [antes (2)](CaixaLancamentoService-antes-2.png).

| | Antes | Depois |
|---|---|---|
| Issues | 9 | |
| Esforço | 1h39min | |
| Segurança / Confiabilidade / Manutenibilidade | 0 / 3 / 8 | |
| Severidade alta / média / baixa / info | 2 / 6 / 1 / 0 | |

As linhas são as do arquivo antes da correção.

| # | Linha | Mensagem | Regra | Qualidade (severidade) | Categoria | Tags | Esforço | Situação | O que foi feito |
|---|---|---|---|---|---|---|---|---|---|
| 1 | 21 | Remova esta injeção em campo e use injeção por construtor. | java:S6813 | Confiabilidade (média), Manutenibilidade (média) | Consistência | — | 5min | Aberta | |
| 2 | 24 | Remova esta injeção em campo e use injeção por construtor. | java:S6813 | Confiabilidade (média), Manutenibilidade (média) | Consistência | — | 5min | Aberta | |
| 3 | 27 | Remova o campo "dataHoraAtual" e declare-o como variável local nos métodos em que é usado. | java:S1450 | Manutenibilidade (baixa) | Intencionalidade | pitfall | 5min | Aberta | |
| 4 | 29 | Adicione um comentário explicando por que este método está vazio, lance uma UnsupportedOperationException ou complete a implementação. | java:S1186 | Manutenibilidade (alta) | Intencionalidade | suspicious | 5min | Aberta | |
| 5 | 33 | Refatore este método para reduzir sua Complexidade Cognitiva de 19 para os 15 permitidos. | java:S3776 | Manutenibilidade (alta) | Adaptabilidade | brain-overload | 9min | Aberta | |
| 6 | 41 | Substitua exceções genéricas por exceções específicas da biblioteca ou por uma exceção própria. | java:S112 | Manutenibilidade (média) | Intencionalidade | cwe, error-handling, cert | 20min | Aberta | |
| 7 | 49 | Chame "vlTotalCaixa.isPresent()" antes de acessar o valor. | java:S3655 | Confiabilidade (média) | Intencionalidade | cwe, symbolic-execution | 10min | Aberta | |
| 8 | 75 | Substitua exceções genéricas por exceções específicas da biblioteca ou por uma exceção própria. | java:S112 | Manutenibilidade (média) | Intencionalidade | cwe, error-handling, cert | 20min | Aberta | |
| 9 | 82 | Substitua exceções genéricas por exceções específicas da biblioteca ou por uma exceção própria. | java:S112 | Manutenibilidade (média) | Intencionalidade | cwe, error-handling, cert | 20min | Aberta | |
