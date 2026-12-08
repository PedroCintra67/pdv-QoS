# SonarQube: issues da VendaService

Evidências da [seção 4.5 do Relatório de Inspeção](https://docs.google.com/document/d/1g6ThHrFp_ZEq-zdRC6SmPyf9lSO61XXI3qR9TqQM0Ts/edit?tab=t.1yxrv4kn09x2). As capturas do SonarQube Community Build 26.9, em modo MQR, mostram a consulta filtrada por `VendaService.java`. A linha de base foi analisada em 04/12/2026, no commit `e8470a9`. A captura final é da revisão `da8c8ae`, integrada pelo [PR #134](https://github.com/drbarros2004/pdv-QoS/pull/134).

Prints de antes: [1](VendaService-antes-1.png), [2](VendaService-antes-2.png), [3](VendaService-antes-3.png), [4](VendaService-antes-4.png), [5](VendaService-antes-5.png), [6](VendaService-antes-6.png), [7](VendaService-antes-7.png) e [8](VendaService-antes-8.png).

Print de depois: [VendaService com 0 issues](VendaService-depois.png).

| | Antes | Depois |
|---|---:|---:|
| Issues | 38 | 0 |
| Esforço | 6h43min | 0 |

As ocorrências abaixo foram agrupadas por regra. O esforço é a estimativa do SonarQube.

| Regra | Ocorrências | Esforço | Correção |
|---|---:|---:|---|
| S6813: injeção em campo | 11 | 55min | Recebe as dependências pelo construtor. |
| S3776: complexidade cognitiva | 1 | 12min | Separa os fluxos à vista e a prazo. |
| S5411: expressão booleana | 1 | 5min | Usa booleano primitivo. |
| S112: exceções genéricas | 11 | 3h40min | Usa exceções específicas e preserva a causa das falhas de persistência. |
| S106: saída no console | 3 | 30min | Registra falhas com SLF4J. |
| S3655: acesso a Optional sem verificação | 2 | 20min | Valida a presença do título e do caixa. |
| S2234: ordem dos argumentos | 2 | 10min | Alinha desconto e acréscimo entre chamadas e parâmetros. |
| S117: nomes de variáveis locais | 3 | 6min | Renomeia as variáveis em camelCase. |
| S107: excesso de parâmetros | 1 | 20min | Reduz os parâmetros ao separar o fluxo a prazo. |
| S1172: parâmetros sem uso | 2 | 10min | Remove os parâmetros sem uso. |
| S2143: API de datas | 1 | 15min | Mantém os cálculos com `java.time` e concentra as conversões JDBC em `DataAtual`. |
