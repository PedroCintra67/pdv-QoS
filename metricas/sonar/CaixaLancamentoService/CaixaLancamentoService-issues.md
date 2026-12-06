# SonarQube: issues da CaixaLancamentoService

Anotações para o relatório de inspeção (#107). SonarQube Community Build 26.9, modo MQR, perfil "Sonar way". Análise "antes" em 04/12/2026 às 19:31 UTC, antes de qualquer mudança na classe, e "depois" em 06/12/2026 às 17:11 UTC, com a classe corrigida no #116 e na correção do SonarQube.

Prints: [antes (1)](CaixaLancamentoService-antes-1.png), [antes (2)](CaixaLancamentoService-antes-2.png), [depois](CaixaLancamentoService-depois.png).

| | Antes | Depois |
|---|---|---|
| Issues | 9 | 0 |
| Esforço | 1h39min | 0 |
| Segurança / Confiabilidade / Manutenibilidade | 0 / 3 / 8 | 0 / 0 / 0 |
| Severidade alta / média / baixa / info | 2 / 6 / 1 / 0 | 0 / 0 / 0 / 0 |

As linhas são as do arquivo antes da correção.

| # | Linha | Mensagem | Regra | Qualidade (severidade) | Categoria | Tags | Esforço | Situação | O que foi feito |
|---|---|---|---|---|---|---|---|---|---|
| 1 | 21 | Remova esta injeção em campo e use injeção por construtor. | java:S6813 | Confiabilidade (média), Manutenibilidade (média) | Consistência | — | 5min | Corrigida | O repositório passou a vir pelo construtor, em campo `final` |
| 2 | 24 | Remova esta injeção em campo e use injeção por construtor. | java:S6813 | Confiabilidade (média), Manutenibilidade (média) | Consistência | — | 5min | Corrigida | O `UsuarioService` saiu da classe, porque não era usado |
| 3 | 27 | Remova o campo "dataHoraAtual" e declare-o como variável local nos métodos em que é usado. | java:S1450 | Manutenibilidade (baixa) | Intencionalidade | pitfall | 5min | Corrigida | O campo saiu, e a data passou a ser criada dentro do método, na hora de gravar (o serviço é singleton, então o campo era compartilhado entre requisições) |
| 4 | 29 | Adicione um comentário explicando por que este método está vazio, lance uma UnsupportedOperationException ou complete a implementação. | java:S1186 | Manutenibilidade (alta) | Intencionalidade | suspicious | 5min | Corrigida | O construtor vazio deu lugar ao construtor que recebe o repositório |
| 5 | 33 | Refatore este método para reduzir sua Complexidade Cognitiva de 19 para os 15 permitidos. | java:S3776 | Manutenibilidade (alta) | Adaptabilidade | brain-overload | 9min | Corrigida | Saíram os dois ternários que repetiam o teste do `if` de fora |
| 6 | 41 | Substitua exceções genéricas por exceções específicas da biblioteca ou por uma exceção própria. | java:S112 | Manutenibilidade (média) | Intencionalidade | cwe, error-handling, cert | 20min | Corrigida | `IllegalStateException` com mensagem, fora de qualquer `catch`. A condição do caixa fechado foi corrigida (#56), e "Nenhum caixa aberto" e "Caixa fechado..." viraram duas checagens |
| 7 | 49 | Chame "vlTotalCaixa.isPresent()" antes de acessar o valor. | java:S3655 | Confiabilidade (média) | Intencionalidade | cwe, symbolic-execution | 10min | Corrigida | O lançamento sem caixa é barrado antes, e o saldo nulo conta como zero, como no trigger |
| 8 | 75 | Substitua exceções genéricas por exceções específicas da biblioteca ou por uma exceção própria. | java:S112 | Manutenibilidade (média) | Intencionalidade | cwe, error-handling, cert | 20min | Corrigida | O primeiro `catch` saiu, e as validações lançam `IllegalStateException` ou `IllegalArgumentException` com mensagem |
| 9 | 82 | Substitua exceções genéricas por exceções específicas da biblioteca ou por uma exceção própria. | java:S112 | Manutenibilidade (média) | Intencionalidade | cwe, error-handling, cert | 20min | Corrigida | `IllegalStateException`, guardando a exceção do banco como causa |
