# Entrega 2 — guia do grupo (COS482)

Guia interno da Entrega 2 (30% da nota, prazo 06/12/2026). As tarefas estão no milestone [Entrega 2](https://github.com/drbarros2004/pdv-QoS/milestone/2).

O ambiente continua o mesmo da Entrega 1: pré-requisitos, clone e comandos do dia a dia estão nas seções 1 a 3 de [ENTREGA1.md](ENTREGA1.md).

## 1. O que entregar

| Item | Issues | Ferramenta |
|---|---|---|
| Melhorar e ampliar os testes unitários, isolando dependências | #67 | JUnit 4 + Mockito |
| Testes de integração | #69 | JUnit 4 + MySQL do Docker |
| Medidas da ISO/IEC 25010 com GQM | #72 | Google Docs |
| Testes de sistema, pelo menos 1 E2E por integrante | #73 | Selenium configurado para `VendaService` (ver a seção 7) |
| Técnicas funcional, estrutural (≥ 80% de arestas) e baseada em defeitos (≥ 80% de mutação) | #74 | JaCoCo (ver a seção 4) e PIT (ver a seção 6) |
| Relatório de inspeção, com print antes e depois das correções | #75 | SonarQube, ver a seção 5 |
| Plano de Teste, README e slides | #71, #76, #77 | — |

## 2. Divisão das classes

Cada um continua com a classe da Entrega 1. As metas de cobertura de arestas e de escore de mutação valem para ela. Para o E2E, a sugestão é usar a funcionalidade dos testes manuais.

| Integrante | Classe | CC da classe / maior método (PMD) | Funcionalidade (manual e E2E) |
|---|---|---|---|
| Daniel Barros | `service/CaixaService.java` | 43 / 21 | Abertura e fechamento de caixa |
| Bernardo Pozzato | `service/RecebimentoService.java` | 41 / 24 | Cadastro de pessoas |
| Guilherme Hu | `service/CaixaLancamentoService.java` | 19 / 17 | Suprimento e retirada de caixa |
| Gabriel Schmitz | `service/notafiscal/NotaFiscalItemService.java` | 36 / 21 | Cadastro e edição de produtos |
| Pedro Cintra | `service/VendaService.java` | 48 / 19 | Fechamento de venda |

## 3. Convenções

- Os testes conferem o que a classe **deveria** fazer (regra do domínio), não o que ela faz hoje. Se o teste falha, achamos um defeito: abre issue e a correção entra junto com as do Sonar.
- **Tire o print do Sonar "antes" antes de mexer na sua classe**, inclusive para corrigir bug. Senão o print não mostra os problemas.
- Cada um cria a própria sub-issue de cada item, se atribui e coloca no milestone "Entrega 2".
- Branch, PR e issues de bug seguem a seção 7 de [ENTREGA1.md](ENTREGA1.md).
- O que não estiver linkado no `README.md` não é avaliado.

Onde fica cada coisa:

| O quê | Onde |
|---|---|
| Testes unitários | `src/test/java/...`, no mesmo pacote da classe: `<Classe>Test.java` |
| Testes de integração | no mesmo pacote da classe: `<Classe>IntegrationTest.java` |
| Testes E2E (Selenium) | `src/test/java/net/originmobi/pdv/e2e/<Funcionalidade>E2EIT.java` |
| Prints e tabela do SonarQube | `metricas/sonar/<Classe>/` |
| Prints do PIT (um só para o grupo, cada um inclui a sua classe) | `metricas/pit/escore-de-mutacao.png` e `escore-de-mutacao-antes.png` |
| Relatório individual | `docs/ROADMAP_ENTREGA2_<NOME>.md` |

## 4. JaCoCo

O relatório é reproduzível a partir do commit. Para gerar o relatório do estado da Entrega 1 (útil para prints de "antes" nos slides), usar esses comandos com worktree vazia:

```sh
git switch --detach fc0c852 # último commit da Entrega 1
docker compose run --rm pdv-app mvn clean test "-Dmaven.clean.failOnError=false" "-Dmaven.test.failure.ignore=true"
docker compose run --rm --no-deps -v "${PWD}/target:/host-target" pdv-app cp -r target/site/jacoco /host-target/
start target/jacoco/index.html
git switch master
```

Para o relatório do estado atual, rode só o 2º e o 3º comando, sem trocar de commit. No relatório, a coluna **Branches** da sua classe é o critério todas-arestas (meta ≥ 80%).

## 5. SonarQube

O SonarQube roda em Docker separado do pdv, na porta 9000. A análise roda em outro container com Java 17, porque o SonarQube não aceita mais o Java 8 do `pdv-app`.

Comandos para subir e derrubar docker do sonarqube:

```sh
# sobe o SonarQube
docker compose -p sonarqube -f docker-compose.sonarqube.yml up -d

# derruba (os dados ficam salvos, -v apaga tudo)
docker compose -p sonarqube -f docker-compose.sonarqube.yml down
```

Abra http://localhost:9000 e entre com `admin` / `admin`. Na primeira vez ele vai pedir para trocar a senha.

Gerar o token (só uma vez):

1) Clique no seu avatar (canto superior direito) → My Account → Security
2) Em "Generate Tokens", dê um nome (tipo `pdv`), escolha o tipo **Global Analysis Token** e clique em Generate
3) Copie o token. Ele só aparece uma vez. **Não coloque o token em nenhum arquivo do repositório**

Rodar a análise:

```sh
# compila o projeto e manda a análise para o servidor
docker compose -p sonarqube -f docker-compose.sonarqube.yml run --rm -e SONAR_TOKEN=<seu token> scanner
```

Quando terminar, aparece `BUILD SUCCESS` e o projeto fica em http://localhost:9000/dashboard?id=net.originmobi%3Apdv.

Ver os problemas da sua classe:

1) Apertando o link acima, no menu da esquerda, aperte a seção de **Issues** dentro de "Analysis"
2) No filtro da esquerda, em **File**, procure a sua classe
3) Tire o print da lista e salve em `metricas/sonar/<SuaClasse>/<SuaClasse>-antes.png` e no relatório de inspeção: https://docs.google.com/document/d/1g6ThHrFp_ZEq-zdRC6SmPyf9lSO61XXI3qR9TqQM0Ts/edit?tab=t.1yxrv4kn09x2

Para o print do "depois": corrija a classe, rode a análise de novo e tire o print do mesmo filtro, salvando-o em `metricas/sonar/<SuaClasse>/<SuaClasse>-depois.png`. Na mesma pasta, monte o `<SuaClasse>-issues.md` com uma linha por problema: linha, regra e o que foi feito. Modelo: [CaixaService-issues.md](../metricas/sonar/CaixaService/CaixaService-issues.md). Em seguida, coloque os prints e a explicação do que mudou no relatório de inspeção.

## 6. PIT

Inclua a sua classe em `<targetClasses>` e o teste dela em `<targetTests>`, no `pom.xml`.

```sh
docker compose run --rm --no-deps pdv-app mvn test-compile pitest:mutationCoverage "-DtimestampedReports=false"
docker compose run --rm --no-deps -v "${PWD}/target:/host-target" pdv-app cp -r target/pit-reports /host-target/
start target/pit-reports/net.originmobi.pdv.service/index.html
```

O escore é a coluna **Mutation Coverage** da sua classe (meta ≥ 80%). Depois de incluir a sua, atualize o print [metricas/pit/escore-de-mutacao.png](../metricas/pit/escore-de-mutacao.png).

O print do "antes" das 5 classes está em [metricas/pit/escore-de-mutacao-antes.png](../metricas/pit/escore-de-mutacao-antes.png). Foi tirado no último commit da Entrega 1 (`fc0c852`), com os testes daquela época.

## 7. Resultado individual — Pedro / VendaService

Resultado atual de `VendaService`: 28 testes unitários verdes, 38/38 branches (100%), teste de integração real verde, E2E Selenium verde e 80% de mutation score no PIT.

## 8. Resultado individual — Guilherme / CaixaLancamentoService

### 8.1. Melhora e ampliação dos testes unitários

De modo a melhorar os testes unitários da classe CaixaLancamentoService (e facilitar na próxima etapa do trabalho de aplicar a técnica funcional), decidi escrever e formalizar os requisitos dessa classe. Como o pdv não tem documento de requisitos, a tabela abaixo foi escrita com base no que eu analisei do código-fonte e do funcionamento testado na tela de suprimento e retirada. Ela formaliza os resultados esperados que já guiaram os casos manuais LC01 a LC17 da [planilha](https://docs.google.com/spreadsheets/d/1Cty37931EZiXMWSM4s3-YRMZzpC-lXd195lgLeqfwbk) e as issues da Entrega 1. Os testes de [CaixaLancamentoServiceTest](../src/test/java/net/originmobi/pdv/service/CaixaLancamentoServiceTest.java) são numerados pelo requisito que conferem (`testR1_...` a `testR9_...`).

| Req. | O que a classe deve fazer | De onde veio | O que gerou |
|---|---|---|---|
| R1 | Só lançar em caixa aberto. Sem caixa: recusar com "Nenhum caixa aberto". Caixa fechado: recusar com "Caixa fechado, não é possível realizar lançamento" | Código: o `if` que deveria barrar o caixa fechado e a mensagem "Nenhum caixa aberto" já existiam | LC14, #56 |
| R2 | O valor é obrigatório e maior que zero. Caso contrário, recusar com "Valor do lançamento inválido" | Código, que só inverte o sinal de valor maior que zero, e a `RecebimentoService`, que já recusa valor inválido do mesmo jeito | LC08, LC15, #57, #59 |
| R3 | A observação tem no máximo 250 caracteres. Acima disso recusar com "Quantidade máxima de caracteres para observação é de 250" | `@Size(max = 250)` da entidade e `VARCHAR(250)` no banco | LC17, #62 |
| R4 | Saída não pode ser maior que o saldo do caixa (igual pode). Se for maior, recusar com "Saldo insuficiente para realizar esta operação". Saldo nulo conta como zero | Código, que já conferia o saldo com essa mensagem, e trigger, que trata saldo nulo como zero | LC05 a LC07 |
| R5 | Saída é gravada com valor negativo e entrada com valor positivo | Código, que inverte o sinal da saída, e trigger, que soma o valor no saldo | LC03 |
| R6 | Observação vazia ou nula recebe o texto padrão: "Sangria de caixa" na sangria e "Suprimento de caixa" no suprimento. Nos outros tipos fica vazia. Observação preenchida é mantida | Código | LC02, LC04 |
| R7 | A data de cadastro é a do momento do lançamento | Código | — |
| R8 | Erro ao gravar é avisado com "Erro ao realizar lançamento, chame o suporte", guardando o erro original como causa | Código, que já tinha essa mensagem, e a `CaixaService`, que guarda a causa do mesmo jeito | #62 |
| R9 | `lancamentosDoCaixa` devolve os lançamentos do caixa. Sem caixa, ou com um caixa que não existe, devolve lista vazia | Código, e o `CaixaController`, que passa caixa nulo quando o código da tela não existe | — |

Toda recusa é uma exceção com mensagem, e nada é salvo.

### 8.2. Técnica funcional

Os testes da `CaixaLancamentoService` foram aprimorados com as técnicas funcionais de classes de equivalência, valores-limite e tabela de decisão. Os números das classes (CE1, CE2...) são os mesmos da legenda e dos comentários de cada teste. Um teste válido cobre o máximo de classes válidas, e cada classe inválida tem um teste só para ela, para um erro não esconder o outro.

Classes de equivalência do método `lancamento`. Tipo não tem classe inválida, porque o `CaixaController` e os outros services sempre passam um valor do enum.

| Condição | Classes válidas | Classes inválidas |
|---|---|---|
| Caixa | aberto (CE1) | ausente (CE2); fechado (CE3) |
| Valor | maior que zero (CE4) | nulo (CE5); zero (CE6); negativo (CE7) |
| Observação | vazia (CE8); nula, que vale como vazia (CE9); preenchida com até 250 caracteres (CE10) | mais de 250 caracteres (CE11) |
| Estilo e saldo | entrada, com qualquer saldo (CE12); saída até o saldo (CE13) | saída acima do saldo (CE14); saída com saldo nulo, que conta como zero (CE15) |
| Tipo | sangria (CE16); suprimento (CE17); outro tipo (CE18) | — |
| Gravação | sem falha (CE19) | falha ao salvar (CE20) |

Classes de equivalência do método `lancamentosDoCaixa`.

| Condição | Classes válidas | Classes inválidas |
|---|---|---|
| Lançamentos | caixa com lançamentos (CE21); caixa sem lançamentos (CE22); outros caixas com lançamentos no banco, que não podem aparecer (CE23) | sem caixa, que devolve lista vazia (CE24) |

Quem separa os lançamentos de cada caixa é a consulta do repository no banco. Como no teste unitário o repository é um mock, o `testR9_LancamentosDoCaixa` só confere que a lista vem do repository (CE21), e as quatro classes são testadas com o banco nos testes de integração (seção 8.5).

Valores-limite, com o caixa de saldo R$ 100 do `@Before`:

| Valor | Classe | Por que | Teste |
|---|---|---|---|
| valor -0,01 | inválida (CE7) | logo abaixo do zero | `testR2_SangriaNegativa` |
| valor 0,00 | inválida (CE6) | o limite | `testR2_ValorZero` |
| valor 0,01 | válida (CE4) | logo acima do zero | `testR2_ValorUmCentavo` |
| observação com 250 caracteres | válida (CE10) | o limite | `testR3_Observacao250Caracteres` |
| observação com 251 caracteres | inválida (CE11) | logo acima do limite | `testR3_Observacao251Caracteres` |
| saída de 100,00 | válida (CE13) | igual ao saldo | `testR4_SangriaIgualAoSaldo` |
| saída de 100,01 | inválida (CE14) | logo acima do saldo | `testR4_SangriaUmCentavoAcimaDoSaldo` |

Tabela de decisão 1, saída e saldo. Na entrada o saldo não importa (–).

| | Regra 1 | Regra 2 | Regra 3 |
|---|---|---|---|
| C1 estilo é saída | N | S | S |
| C2 valor maior que o saldo | – | N | S |
| A1 grava com valor positivo | X | | |
| A2 grava com valor negativo | | X | |
| A3 recusa com "Saldo insuficiente para realizar esta operação" | | | X |
| Testes | `testR5_SuprimentoFicaPositivo` | `testR5_SangriaViraNegativa` | `testR4_SangriaUmCentavoAcimaDoSaldo`, `testR4_SangriaEmCaixaSemSaldo` |

Tabela de decisão 2, observação gravada. C2 e C3 não valem juntas, e com a observação preenchida o tipo não importa.

| | Regra 1 | Regra 2 | Regra 3 | Regra 4 |
|---|---|---|---|---|
| C1 observação vazia ou nula | S | S | S | N |
| C2 tipo é sangria | S | N | N | – |
| C3 tipo é suprimento | N | S | N | – |
| A1 grava "Sangria de caixa" | X | | | |
| A2 grava "Suprimento de caixa" | | X | | |
| A3 grava vazia | | | X | |
| A4 mantém a observação digitada | | | | X |
| Testes | `testR6_SangriaSemObservacao`, `testR6_ObservacaoNula` | `testR6_SuprimentoSemObservacao` | `testR6_OutroTipoSemObservacao` | `testR6_ComObservacao` |

### 8.3. Técnica estrutural

O critério é todas-arestas, medido pelo contador Branches do JaCoCo na `CaixaLancamentoService` (comandos na seção 4).

| Momento | Branches | Linhas |
|---|---|---|
| Linha de base (A5) | 0/22 (0%) | 2/33 (6,1%) |
| Fim da Entrega 1 (`fc0c852`) | 22/22 (100%) | 33/33 (100%) |
| Testes por requisito (#116) | 26/28 (92,9%) | 34/34 (100%) |
| Correção do SonarQube | 20/20 (100%) | 32/32 (100%) |

No #116, os 2 branches que faltavam eram o lado falso dos dois ternários da observação padrão, que repetiam o teste do `if` de fora e por isso nunca executavam. A correção do SonarQube tirou os ternários, e os mesmos testes passaram a cobrir todos os branches.

### 8.4. Técnica baseada em defeitos

Escore de mutação do PIT, com os mutadores padrão e sem tirar nenhum mutante da conta (comandos na seção 6).

| Momento | Mutantes mortos |
|---|---|
| Fim da Entrega 1 (`fc0c852`) | 19/19 (100%) |
| Testes por requisito (#116) | 23/23 (100%) |
| Correção do SonarQube | 19/19 (100%) |

Os mutantes que mudam o limite de uma comparação (`<=` vira `<`, `>` vira `>=`) morrem nos testes de valor-limite: o de `valor <= 0` no `testR2_ValorZero`, o de `observação > 250` no `testR3_Observacao250Caracteres` e o de `valor > saldo` no `testR4_SangriaIgualAoSaldo`.

### 8.5. Testes de integração

A `CaixaLancamentoService` só grava o lançamento pelo `CaixaLancamentoRepository`, e quem atualiza o saldo do caixa é o próprio banco, com o trigger `tr_atualizaValoresCaixa`, que roda a cada lançamento gravado. Como nos testes unitários o repository é um mock, o lançamento nunca chega ao banco e o trigger não roda, por isso os testes de [CaixaLancamentoServiceIntegrationTest](../src/test/java/net/originmobi/pdv/service/CaixaLancamentoServiceIntegrationTest.java) usam o repository e o MySQL de verdade, de modo a conferir se o lançamento gravado pelo service atualiza o saldo do jeito certo. Esses testes seguem a abordagem bottom-up, em que as unidades de baixo (o repository e o banco) são as reais e o próprio teste faz o papel de driver, chamando o service.

Os requisitos e as classes de equivalência são os mesmos dos testes unitários, mas aqui só entram as classes que chegam ao banco, já que as que o service recusa antes de gravar não dependem dele e já foram testadas nos unitários. Pelo mesmo motivo, as classes do `lancamentosDoCaixa` (CE21 a CE24, da seção 8.2) são testadas aqui, porque quem separa os lançamentos de cada caixa é a consulta no banco.

| Teste | Classes | O que confere |
|---|---|---|
| `testR5_Suprimento` | CE1, CE4, CE8, CE12, CE17, CE19 | suprimento de R$ 50 num caixa de R$ 100 deixa o saldo em 150 |
| `testR4_SangriaIgualAoSaldo` | CE13 (limite), CE16 | sangria de R$ 100 deixa o saldo em 0 e fica gravada como -100 |
| `testR4_SangriaUmCentavoAcimaDoSaldo` | CE14 (limite), CE22 | sangria de R$ 100,01 é recusada, nada é gravado e o saldo continua 100 |
| `testR4_SuprimentoEmCaixaSemSaldo` | CE12, com saldo nulo | suprimento de R$ 10 num caixa sem saldo deixa o saldo em 10 |
| `testR3_Observacao250Caracteres` | CE10 (limite) | observação de 250 caracteres é gravada inteira |
| `testR8_FalhaAoGravar` | CE20 | erro do banco ao gravar vira a mensagem do R8 |
| `testR1_CaixaFechado` | CE3, CE22 | lançamento em caixa fechado é recusado, nada é gravado e o saldo continua 100 (#56) |
| `testR9_LancamentosDoCaixa` | CE21, CE23 | com lançamentos em dois caixas, volta só os do caixa pedido |
| `testR9_SemCaixa` | CE24 | sem caixa, volta lista vazia mesmo com lançamentos no banco |

Para rodar e subir o banco:

```sh
docker compose run --rm pdv-app mvn test -Dtest=CaixaLancamentoServiceIntegrationTest
```

Os 9 testes passam. Com a classe da Entrega 1, três falhavam: o do caixa fechado, que era aceito (#56), o do saldo insuficiente, que voltava como mensagem e não como exceção, e o da falha ao gravar, que perdia o erro original.

### 8.6. Testes de sistema (E2E)

Os testes unitários e de integração chamam o service direto, sem passar pela tela. Os testes de [SuprimentoRetiradaE2EIT](../src/test/java/net/originmobi/pdv/e2e/SuprimentoRetiradaE2EIT.java) usam o Selenium para fazer o suprimento e a retirada como o usuário faz, na tela de gerenciar caixa, e conferem o alerta, a tabela de lançamentos e o saldo na tela, além do saldo gravado no banco. Assim entram no teste o JavaScript da tela (a máscara do valor e o recarregamento da tabela e dos saldos), o `CaixaController` e o login.

Cada teste vem de um caso manual da planilha e usa as mesmas classes de equivalência dos testes unitários. Como o teste de sistema é o mais lento, ficaram só os fluxos principais e os dois limites do saldo. A tela é operada por um Page Object (`PaginaGerenciarCaixa`), com as asserções no teste, e todas as esperas são explícitas, sem `Thread.sleep`.

| Teste | Caso manual | Classes | O que confere |
|---|---|---|---|
| `testR5_Suprimento` | LC01 | CE1, CE4, CE10, CE12, CE17, CE19 | suprimento de R$ 50 com observação aparece na tabela e deixa o saldo em 150 |
| `testR4_SangriaIgualAoSaldo` | LC06 | CE8, CE13 (limite), CE16, CE19 | retirada de R$ 100 sem observação aparece como "Sangria de caixa", com -100, e deixa o saldo em 0 |
| `testR4_SangriaUmCentavoAcimaDoSaldo` | LC05 | CE14 (limite) | retirada de R$ 100,01 mostra "Saldo insuficiente para realizar esta operação", nada é gravado e o saldo continua 100 |
| `testR1_CaixaFechado` | LC14 | CE3 | com a tela aberta, o caixa é fechado (como em outra aba) e o suprimento mostra "Caixa fechado, não é possível realizar lançamento" (#56) |

Para rodar, subir o banco, a aplicação e o Selenium, esperar a aplicação iniciar e rodar o teste:

```sh
docker compose -f docker-compose.yml -f docker-compose.e2e.yml up -d pdv-db selenium pdv-app
docker compose -f docker-compose.yml -f docker-compose.e2e.yml run --rm --no-deps pdv-app mvn test -Dtest=SuprimentoRetiradaE2EIT
```

Os 4 testes passam. O caixa de cada teste é criado direto no banco, porque a abertura de caixa já é testada no E2E do Daniel (seção 10), e é apagado no fim.

## 9. Resultado individual — Bernardo / RecebimentoService

Resultado atual de `RecebimentoService`: 43 testes unitários verdes, 34/34 branches (100%), 7 testes de integração verdes, 2 E2E Selenium verdes, 98% de mutation score no PIT e SonarQube de 33 issues para 0. Defeitos #13, #14, #27, #102, #103 e #104 corrigidos.

Testes: [unitários](../src/test/java/net/originmobi/pdv/service/RecebimentoServiceTest.java), [integração](../src/test/java/net/originmobi/pdv/service/RecebimentoServiceIntegrationTest.java), [E2E do cadastro de pessoas](../src/test/java/net/originmobi/pdv/e2e/PessoaCadastroE2EIT.java) e [data de nascimento](../src/test/java/net/originmobi/pdv/service/PessoaServiceTest.java). Issues do SonarQube em [metricas/sonar/RecebimentoService/RecebimentoService-issues.md](../metricas/sonar/RecebimentoService/RecebimentoService-issues.md).

### Técnica funcional

Os casos de teste de `RecebimentoService` foram projetados com classes de equivalência, valores-limite e tabela de decisão. Cada linha aponta o teste que cobre o caso.

#### Classes de equivalência — `receber`

| Entrada | Classe válida | Classes inválidas | Testes |
|---|---|---|---|
| `codtitulo` | título existente | `0`, `null`, inexistente | `testReceberTituloZero`, `testReceberTituloNulo`, `testReceberTituloInexistente` |
| `codreceber` | recebimento aberto | inexistente, já processado | `testReceberRecebimentoInexistente`, `testReceberJaProcessado` |
| `vlrecebido` | `0 < v <= saldo das parcelas em centavos` | `<= 0`, `> saldo` | `testReceberValorZero`, `testReceberValorNegativo`, `testReceberAcimaDoTotal`, `testReceberValorMaiorQueSaldoDasParcelas` |
| parcelas do recebimento | lista com parcelas | lista vazia | `testReceberSemParcelas` |
| tipo do título | `DIN` (caixa), `CARTDEB`/`CARTCRED` (cartão) | — | `testReceberDinheiro`, `testReceberCartaoDebito`, `testReceberCartaoCredito` |
| caixa (título `DIN`) | aberto | nenhum aberto | `testReceberDinheiroSemCaixaAberto` |

#### Classes de equivalência — `abrirRecebimento` e `remover`

| Entrada | Classe válida | Classes inválidas | Testes |
|---|---|---|---|
| parcela | não quitada, do cliente | quitada, de outro cliente | `testAbrirRecebimentoParcelaQuitada`, `testAbrirRecebimentoSegundaParcelaQuitada`, `testAbrirRecebimentoOutroCliente` |
| `codpes` | cliente existente (mesmo valor, qualquer objeto `Long`) | inexistente | `testAbrirRecebimento`, `testAbrirRecebimentoMesmoClienteIdsDistintos`, `testAbrirRecebimentoClienteInexistente`, `testAbrirRecebimentoClienteNaoEncontradoComParcelaValida` |
| recebimento a remover | aberto | processado | `testRemoverRecebimentoAberto`, `testRemoverRecebimentoProcessado` |

#### Valores com fração de centavo

O valor recebido e o saldo de cada parcela são arredondados em centavos antes de validar, quitar e lançar.

| Caso | Esperado | Teste |
|---|---|---|
| recebe 30,004 | abate e lança 30,00 | `testReceberValorRecebidoComFracaoDeCentavo` |
| parcela com saldo 49,996, recebe 50,00 | abatido = lançado = 50,00 | `testReceberTotalAbatidoIgualAoValorLancado`, `saldoComFracaoDeCentavoAbateOMesmoValorLancado` |
| 2 parcelas de 49,996, recebe 100,00 | 50,00 em cada parcela | `testReceberVariasParcelasComFracaoDeCentavo` |
| recebimento antigo com total gravado 99,992, recebe 100,00 | aceita, porque o limite é o saldo das parcelas | `testReceberRecebimentoAbertoComSomaBruta`, `recebimentoAbertoPelaVersaoAnteriorPodeSerQuitado` |
| abertura com 3 parcelas de 33,334 | total 99,99 | `testAbrirRecebimentoSomaParcelasEmCentavos` |

#### Valores-limite de `vlrecebido` (parcelas de R$ 50 + R$ 50, saldo R$ 100)

| Valor | Esperado | Teste |
|---|---|---|
| -1,00 | rejeita | `testReceberValorNegativo` |
| 0,00 | rejeita | `testReceberValorZero` |
| 0,01 | aceita, só a 1ª parcela | `testReceberValorMinimo` |
| 30,00 | parcial da 1ª parcela | `testReceberParcial` |
| 50,00 | quita exatamente a 1ª | `testReceberValorIgualPrimeiraParcela` |
| 80,00 | quita a 1ª e abate na 2ª | `testReceberDistribuido` |
| 100,00 | quita as duas | `testReceberTotal` |
| 100,01 | rejeita | `testReceberAcimaDoTotal`, `testReceberTotalComCentavosArredondados` |

#### Tabela de decisão de `receber`

| Regra | Título válido | Recebimento aberto | 0 < valor ≤ saldo | Tem parcelas | Tipo | Caixa aberto | Resultado | Teste |
|---|---|---|---|---|---|---|---|---|
| R1 | não | — | — | — | — | — | "Selecione um título..." / "Título não encontrado" | `testReceberTitulo*` |
| R2 | sim | não | — | — | — | — | "Recebimento não encontrado" / "já esta fechado" | `testReceberRecebimentoInexistente`, `testReceberJaProcessado` |
| R3 | sim | sim | > saldo | sim | — | — | "superior aos títulos" | `testReceberAcimaDoTotal`, `testReceberValorMaiorQueSaldoDasParcelas` |
| R4 | sim | sim | sim | não | — | — | "não possue parcelas" | `testReceberSemParcelas` |
| R5 | sim | sim | ≤ 0 | sim | — | — | "Valor de recebimento inválido" | `testReceberValorZero`, `testReceberValorNegativo` |
| R6 | sim | sim | sim | sim | DIN | não | "Nenhum caixa aberto", nada quitado | `testReceberDinheiroSemCaixaAberto` |
| R7 | sim | sim | sim | sim | DIN | sim | quita parcelas + lançamento de caixa | `testReceberDinheiro` |
| R8 | sim | sim | sim | sim | cartão | — | quita parcelas + lançamento de cartão | `testReceberCartaoDebito`, `testReceberCartaoCredito`, `testReceberCartaoNaoConsultaCaixa` |

#### Classes de equivalência — data de nascimento no cadastro de pessoas

| Entrada | Classe válida | Classes inválidas | Testes |
|---|---|---|---|
| `data_nascimento` | `dd/mm/aaaa` com data existente | com sufixo (`15/01/2000abc`), data inexistente (`31/02/2000`), nula | `testCadastrarDataDeNascimento*` (`PessoaServiceTest`), `cadastraPessoaPelaInterface` (E2E) |

#### Fora das classes: `vlacrescimo` e `vldesconto`

`receber` também recebe acréscimo e desconto, mas eles não entram nas classes de equivalência porque hoje não mudam nenhum resultado observável: só são gravados no recebimento (`setValor_acrescimo` e `setValor_desconto`). A quitação chama `parcelas.receber` com `0.00, 0.00` e o lançamento usa só `vlrecebido`. Também não há validação, então um desconto negativo é aceito. O único teste que passa valores diferentes de zero (`testReceberCartaoNaoConsultaCaixa`, com acréscimo 1,00 e desconto 3,00) confere que eles são gravados no recebimento e não alteram a quitação (`parcelas.receber(11, 40.00, 0.00, 0.00)`) nem o lançamento (40,00). Se a regra de acréscimo e desconto for implementada, eles passam a ter classes próprias (`>= 0` válido, negativo inválido).

## 10. Resultado individual — Daniel / CaixaService

Resultado atual de `CaixaService`: 45 testes unitários verdes (28 na Entrega 1), 52/52 branches (100%), 89% de mutation score no PIT, 8 testes de integração e 2 E2E verdes, e SonarQube de 22 issues para 1. Defeitos #21, #22, #23, #84, #125 e #126 corrigidos.

Testes: [unitários](../src/test/java/net/originmobi/pdv/service/CaixaServiceTest.java), [integração](../src/test/java/net/originmobi/pdv/service/CaixaServiceIntegrationTest.java) e [E2E](../src/test/java/net/originmobi/pdv/e2e/CaixaAberturaFechamentoE2EIT.java). Técnica funcional na [seção 4.1 do Relatório Geral](https://docs.google.com/document/d/1g6ThHrFp_ZEq-zdRC6SmPyf9lSO61XXI3qR9TqQM0Ts/edit?tab=t.rhs25j12ut68). Issues do SonarQube em [CaixaService-issues.md](../metricas/sonar/CaixaService/CaixaService-issues.md).

### 10.1. Técnicas estrutural e baseada em defeitos

Branches do JaCoCo (todas-arestas) e Mutation Coverage do PIT, com os mutadores padrão e sem tirar nenhum mutante da conta.

| Momento | Branches | Mutantes mortos |
|---|---|---|
| Linha de base (A5) | 0/44 (0%) | — |
| Fim da Entrega 1 (`fc0c852`) | 41/44 (93,2%) | 47/54 (87%) |
| Agora | 52/52 (100%) | 58/65 (89%) |

Os branches passaram de 44 para 52 com as validações da correção dos defeitos #22, #23, #84 e #125. Nenhum mutante sobrevive: os 7 não mortos são `NO_COVERAGE`, em métodos que só repassam a chamada ao repository (`listaTodos`, `busca`, `caixaAberto` etc.) e que nenhum teste unitário chama. Com mock, esse teste só conferiria o próprio mock.

### 10.2. Integração e sistema

O teste de integração usa o MySQL do Docker para o que o mock não alcança: o trigger que atualiza o saldo do caixa a cada lançamento, a consulta real de caixa aberto e a senha conferida pelo BCrypt contra o hash do banco. O E2E abre um caixa com R$ 100,00 pela tela, fecha pelo modal de senha e confere a tela e o banco; o segundo teste confere que senha errada não fecha o caixa.

```sh
docker compose run --rm pdv-app mvn test -Dtest=CaixaServiceIntegrationTest
docker compose -f docker-compose.yml -f docker-compose.e2e.yml up -d pdv-app selenium
docker compose -f docker-compose.yml -f docker-compose.e2e.yml run --rm --no-deps pdv-app mvn test -Dtest=CaixaAberturaFechamentoE2EIT
```
