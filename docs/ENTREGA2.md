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
| R9 | `lancamentosDoCaixa` devolve os lançamentos do caixa | Código | — |

Toda recusa é uma exceção com mensagem, e nada é salvo.

### 8.2. Técnica funcional

Os testes da `CaixaLancamentoService` foram aprimorados com as técnicas funcionais de classes de equivalência, valores-limite e tabela de decisão. Os números das classes (CE1, CE2...) são os mesmos da legenda e dos comentários de cada teste. Um teste válido cobre o máximo de classes válidas, e cada classe inválida tem um teste só para ela, para um erro não esconder o outro.

Classes de equivalência do método `lancamento`. Estilo e tipo não têm classe inválida, porque o `CaixaController` e os outros services sempre passam um valor do enum.

| Condição | Classes válidas | Classes inválidas |
|---|---|---|
| Caixa | aberto (CE1) | ausente (CE2); fechado (CE3) |
| Valor | maior que zero (CE4) | nulo (CE5); zero (CE6); negativo (CE7) |
| Observação | vazia (CE8); nula, que vale como vazia (CE9); preenchida com até 250 caracteres (CE10) | mais de 250 caracteres (CE11) |
| Estilo e saldo | entrada, com qualquer saldo (CE12); saída até o saldo (CE13) | saída acima do saldo (CE14); saída com saldo nulo, que conta como zero (CE15) |
| Tipo | sangria (CE16); suprimento (CE17); outro tipo (CE18) | — |
| Gravação | sem falha (CE19) | falha ao salvar (CE20) |

O método `lancamentosDoCaixa` só repassa a chamada para o repository e não tem condição, por isso tem um teste só (`testR9_LancamentosDoCaixa`).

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

Os 2 branches que faltam são o lado falso dos dois ternários da observação padrão. Eles repetem o teste do `if` de fora, então nunca executam.

### 8.4. Técnica baseada em defeitos

Escore de mutação do PIT, com os mutadores padrão e sem tirar nenhum mutante da conta (comandos na seção 6).

| Momento | Mutantes mortos |
|---|---|
| Fim da Entrega 1 (`fc0c852`) | 19/19 (100%) |
| Testes por requisito (#116) | 23/23 (100%) |

Os mutantes que mudam o limite de uma comparação (`<=` vira `<`, `>` vira `>=`) morrem nos testes de valor-limite: o de `valor <= 0` no `testR2_ValorZero`, o de `observação > 250` no `testR3_Observacao250Caracteres` e o de `valor > saldo` no `testR4_SangriaIgualAoSaldo`.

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

## 10. Resultado individual — Gabriel / NotaFiscalItemService

### 10.1. Melhora e ampliação dos testes unitários

Para orientar a revisão de [NotaFiscalItemServiceTest](../src/test/java/net/originmobi/pdv/service/notafiscal/NotaFiscalItemServiceTest.java), foram formalizados os requisitos abaixo. Como o pdv não tem documento de requisitos, eles foram reconstruídos pela leitura do código e pelas expectativas adotadas para inserção, quantidade, preço e dados obrigatórios.

Os requisitos se referem a `insere`, incluindo a validação privada `verificaRegraDeTributacao`. CT01 a CT46 correspondem aos testes e à [seção de técnica funcional](https://docs.google.com/document/d/1g6ThHrFp_ZEq-zdRC6SmPyf9lSO61XXI3qR9TqQM0Ts/edit?tab=t.woij1eajj4bd). Os comentários `CTxx` no código ligam os testes à tabela.

| Req. | O que a classe deve fazer | De onde veio | O que gerou |
|---|---|---|---|
| R1 | Só inserir produto existente. Se não existir, recusar informando o motivo | Busca do produto e validação existentes | CT01 |
| R2 | Só inserir em nota existente. A inserção não cria uma nota | Finalidade da operação sobre uma nota previamente criada | CT02 |
| R3 | A quantidade solicitada é inteira e maior que zero. A soma com a quantidade existente não pode ultrapassar 2.147.483.647; se ultrapassar, recusar sem alterar o item | Expectativa adotada para inclusão e limite do tipo `int` usado na quantidade | CT03 a CT09 |
| R4 | Se o produto ainda não estiver listado, criar um item com o produto, a nota e a quantidade solicitados | Fluxo de inclusão existente | CT05, CT06, CT36 |
| R5 | Se o produto já estiver listado, somar a quantidade solicitada e preservar o identificador do item | Fluxo de atualização existente | CT07 a CT09, CT37, CT38 |
| R6 | O preço é obrigatório, finito e maior ou igual a zero. Recusar preço nulo, negativo, NaN ou infinito | Expectativa adotada de preço utilizável no cálculo; preço zero foi mantido como válido | CT10 a CT16 |
| R7 | Usar o preço atual do produto e calcular o total do item como preço × quantidade resultante, inclusive ao somar a item existente | Cálculo existente, mantido como política para o trabalho | CT07, CT08, CT12, CT13, CT36 a CT39 |
| R8 | O produto deve ter tributação associada | Validação existente e seleção da tributação | CT17 |
| R9 | O NCM deve estar preenchido; recusar nulo, vazio ou só com espaços | Validação existente de presença do NCM e expectativa adotada para ausência | CT18 a CT20 |
| R10 | A unidade deve estar preenchida; recusar nula, vazia ou só com espaços. Manter a unidade no item | Validação e cópia da unidade existentes | CT21 a CT23, CT39 |
| R11 | O produto deve indicar substituição tributária como SIM ou NAO. Com SIM, exigir CEST preenchido; com NAO, CEST pode ficar vazio | Indicação do produto e validação condicional existentes; tratamento de ausência adotado no trabalho | CT06, CT24 a CT28 |
| R12 | A regra tributária deve corresponder à UF do destinatário e ao tipo da nota na mesma entrada. Recusar lista nula, vazia ou sem correspondência. Havendo várias compatíveis, usar a última da lista | Seleção existente; política de última correspondência mantida | CT29 a CT35, CT43 a CT46 |
| R13 | Calcular impostos, salvar o item com o imposto retornado e atualizar os totais, nessa ordem. Falha no cálculo impede gravação e totais; falha ao salvar preserva a causa e impede totais; falha nos totais é propagada | Coordenação e testes existentes; preservação da causa adotada para diagnóstico | CT39 a CT42 |

As recusas de validação devem informar o motivo sem calcular impostos, salvar o item ou atualizar os totais. Em R9, R10 e R11, preenchido significa não nulo, não vazio e não composto só por espaços.

Em 06/12/2026, os 24 testes originais passaram. A suíte ampliada apresentou 18 falhas antes das correções e passou com 46 testes depois delas: 23 casos novos, 2 ajustados e 21 reutilizados, consolidando um cenário duplicado. Foram corrigidas as validações de nota, quantidade, preço, campos fiscais e lista nula de regras, o estouro da soma e a preservação da causa ao falhar a gravação. Comando: `docker compose run --rm --no-deps pdv-app mvn -B -ntp test -Dtest=NotaFiscalItemServiceTest`.

### 10.2. Técnica funcional

Os casos foram projetados com classes de equivalência, valores-limite e duas tabelas de decisão: exigência de CEST e seleção tributária por UF e tipo da nota. Cada caso foi comparado à suíte da Entrega 1 para identificar o que reutilizar, ajustar ou acrescentar. As tabelas estão no documento compartilhado.

Os limites são quantidade -1, 0, 1 e 2; preço -0,01, 0,00 e 0,01; e quantidade acumulada M − 1, M e M + 1, com M = 2.147.483.647. Casos de criação, soma, reprecificação e falhas das dependências também são ligados diretamente aos requisitos.

Foram mantidas duas políticas existentes: usar o preço atual do produto em toda a linha (CT38) e selecionar a última regra compatível na lista, sem critério de data (CT35). NCM e CEST são verificados quanto à presença, e a unidade quanto ao preenchimento. Validação por catálogo fiscal e uma nova política de arredondamento ficam fora desta revisão.

### 10.3. Técnica estrutural

Em 06/12/2026, o relatório do JaCoCo para `NotaFiscalItemService` registrou 490/525 instruções cobertas (93%) e 58/58 branches (100%), atingindo a meta de pelo menos 80% de branches. `remove` e `buscaItensNota` permanecem sem testes neste conjunto, com 0% de instruções; os demais métodos ficaram com 100% de instruções.

Comparação reproduzida em diretórios separados, executando as suítes `*ServiceTest` em cada versão:

| Momento | Instruções cobertas | Branches cobertos |
|---|---|---|
| Entrega 1 (`fc0c852`) | 418/453 (92%) | 40/40 (100%) |
| Entrega 2 (`20ad85f`) | 490/525 (93%) | 58/58 (100%) |

### 10.4. Técnica baseada em defeitos

Medição em 06/12/2026 com PIT 1.15.8, para `NotaFiscalItemService` e `NotaFiscalItemServiceTest`. O [relatório preservado](../metricas/pit/NotaFiscalItemService/index.html) e os [detalhes das mutações](../metricas/pit/NotaFiscalItemService/net.originmobi.pdv.service.notafiscal/NotaFiscalItemService.java.html) registram:

| Medida | Resultado |
|---|---|
| Cobertura de linhas | 84/94 (89%) |
| Mutation Coverage | 41/48 (85%) |
| Test Strength | 41/44 (93%) |

Foram mortos 41 dos 48 mutantes, atingindo a meta de pelo menos 80% de escore de mutação. Dos sete restantes, quatro ficaram sem cobertura: três em `remove` e um em `buscaItensNota`. Os três sobreviventes removem o `println` no tratamento de falha de gravação (linha 122) ou substituem `aux + 1` por `aux - 1` na validação tributária (linhas 178 e 187). A impressão não é verificada pela suíte; nas duas contagens, o sinal muda, mas a decisão usa apenas `aux == 0`, preservando a distinção entre nenhuma regra e pelo menos uma regra. Todos os 48 mutantes foram mantidos no resultado.

### 10.5. Testes de integração

A suíte [NotaFiscalItemServiceIntegrationTest](../src/test/java/net/originmobi/pdv/service/notafiscal/NotaFiscalItemServiceIntegrationTest.java) verifica a colaboração de `NotaFiscalItemService` com os serviços de impostos e totais, os repositórios JPA e o MySQL. A estrutura segue os testes de integração de `RecebimentoService` e `VendaService`: contexto Spring real, dados próprios de cada teste e rollback ao final. Após as operações de sucesso, o contexto JPA é sincronizado e limpo, e os resultados são consultados no banco por JDBC.

| Cenário | Verificação |
|---|---|
| Inserir um produto | Quantidade 2 a 25,00 gera item de 50,00, impostos persistidos e total da nota de 52,50 |
| Somar e reprecificar | Acrescentar 2 às 2 unidades existentes, com preço atual de 12,00, mantém os identificadores do item e do imposto e gera total de produtos de 48,00 |
| Inserir dois produtos | Itens de 50,00 e 30,00 permanecem separados; os totais agregam os dois itens |
| Regra de outra UF | Recusa a inclusão e preserva as quantidades de itens/impostos e os totais |
| Quantidade zero em nota com item | Recusa a inclusão e mantém o item, seus impostos e os totais persistidos |

Os dados fiscais usados nos cálculos são ICMS 10%, PIS 2%, COFINS 3% e IPI 5%. A seleção dos cenários parte dos requisitos de inclusão, soma e atualização de totais, verificando resultados persistidos que os mocks dos testes unitários não demonstram.

Execução isolada, a partir da raiz do repositório:

```sh
docker compose -p pdv-integration -f docker-compose.integration.yml run --build --rm tests
```

Esse Compose usa um MySQL sem porta publicada, rede própria e volume de compilação separado. O nome do schema continua `pdv`, pois as migrations o referenciam diretamente. Para encerrar os serviços de teste: `docker compose -p pdv-integration -f docker-compose.integration.yml down`.

Resultado em 06/12/2026: 5 testes executados, 0 falhas, 0 erros e 0 ignorados, com `BUILD SUCCESS` em Java 8 ([registro da execução](../metricas/integracao/NotaFiscalItemService/resultado.txt)). A execução não exigiu alteração de código de produção.

### 10.6. Medição conjunta para as evidências do grupo

Foram exportados dois snapshots separados do código: `fc0c852` (Entrega 1) e `20ad85f` (estado da Entrega 2 medido em 06/12/2026). As suítes `*ServiceTest` passaram com 118 e 190 testes, respectivamente. Os resumos de JaCoCo das cinco classes foram extraídos dos contadores dos relatórios nativos, mantendo links para cada classe.

| Classe | Branches antes (`fc0c852`) | Branches depois (`20ad85f`) | PIT depois: mortos/total |
|---|---|---|---|
| CaixaService | 41/44 (93,2%) | 50/50 (100%) | 57/64 (89%) |
| CaixaLancamentoService | 22/22 (100%) | 26/28 (92,9%) | 23/23 (100%) |
| RecebimentoService | 32/34 (94,1%) | 34/34 (100%) | 42/43 (98%) |
| VendaService | 27/38 (71,1%) | 36/36 (100%) | 56/60 (93%) |
| NotaFiscalItemService | 40/40 (100%) | 58/58 (100%) | 41/48 (85%) |

O PIT conjunto registrou 219/238 mutantes mortos (92%), oito sobreviventes e onze sem cobertura. A execução final usou uma thread e `timeoutConstant=20000` ms, com os mutadores padrão e sem exclusões adicionais. Não houve timeouts ou erros de execução. As cinco classes atingiram individualmente as duas metas. Os resultados representam os commits indicados; mudanças posteriores devem ser medidas novamente para a evidência final do grupo.

### 10.7. Evidências e consolidação do relatório geral

Os relatórios nativos estão em [JaCoCo antes](../metricas/jacoco/antes/index.html), [JaCoCo depois](../metricas/jacoco/depois/index.html) e [PIT depois](../metricas/pit/grupo-depois/index.html). O relatório JaCoCo foi gerado pelo próprio plugin, com filtro das cinco classes e os dados das execuções da seção 10.6. O filtro apenas seleciona as classes exibidas; os contadores de cada classe permanecem iguais aos da análise completa. As classes ficam em dois pacotes, por isso as capturas podem ser separadas assim:

| Página nativa para capturar | Captura PNG |
|---|---|
| [JaCoCo antes: quatro serviços](../metricas/jacoco/antes/net.originmobi.pdv.service/index.html) | [PNG](../metricas/jacoco/grupo-antes-servicos.png) |
| [JaCoCo antes: itens de nota](../metricas/jacoco/antes/net.originmobi.pdv.service.notafiscal/index.html) | [PNG](../metricas/jacoco/grupo-antes-notafiscal.png) |
| [JaCoCo depois: quatro serviços](../metricas/jacoco/depois/net.originmobi.pdv.service/index.html) | [PNG](../metricas/jacoco/grupo-depois-servicos.png) |
| [JaCoCo depois: itens de nota](../metricas/jacoco/depois/net.originmobi.pdv.service.notafiscal/index.html) | [PNG](../metricas/jacoco/grupo-depois-notafiscal.png) |
| [PIT depois: quatro serviços](../metricas/pit/grupo-depois/net.originmobi.pdv.service/index.html) | [PNG](../metricas/pit/escore-de-mutacao-depois-servicos.png) |
| [PIT depois: itens de nota](../metricas/pit/grupo-depois/net.originmobi.pdv.service.notafiscal/index.html) | [PNG](../metricas/pit/escore-de-mutacao-depois-notafiscal.png) |

A [captura PIT antes](../metricas/pit/escore-de-mutacao-antes.png) já reúne as cinco classes, em dois pacotes. As seis capturas da tabela foram obtidas no navegador a partir dos HTMLs nativos e estão preservadas no repositório. Elas representam a comparação dos commits indicada na seção 10.6.

Para a consolidação da parte de Gabriel, usar as seções 10.1–10.6: requisitos e decisões, os CT01–CT46 e os três testes adicionais de remoção, além das medições posteriores à refatoração da seção 10.8 (49 testes unitários, 52/52 branches e PIT de 42/43) e cinco testes de integração aprovados. A análise/finalização da inspeção Sonar, o registro de defeitos confirmados em issues e o E2E de cadastro/edição de produtos continuam como próximas etapas. O relatório geral deve resumir esses resultados e apontar para os documentos detalhados. Esta branch contém os artefatos em andamento; a entrega final deve incorporar os resultados na branch principal.

### 10.8. Correções da inspeção (node 7)

No commit `4a29402`, as cinco dependências de `NotaFiscalItemService` passaram a vir pelo construtor. Os acessos repetidos a Optional foram substituídos por `orElseThrow` e variáveis locais. Foram usadas exceções específicas, preservando as mensagens existentes e a causa das falhas de persistência, e SLF4J substituiu as impressões no console. A busca do item, a soma com detecção de overflow e a seleção tributária foram separadas em métodos menores. A validação tributária deixou de contar regras em dois laços e passou a verificar a presença do tipo esperado.

Os CT01–CT46 foram mantidos. Três testes de regressão foram acrescentados para `remove`: exclusão seguida de atualização dos totais, preservação da causa quando a exclusão falha e mensagem para nota inexistente. A política de preço atual sobre toda a linha e a última regra compatível permanecem.

| Verificação após a refatoração | Resultado |
|---|---|
| Testes unitários de NotaFiscalItemService | 49 aprovados |
| Regressão `*ServiceTest` | 193 aprovados |
| Integração de itens de nota fiscal | 5 aprovados |
| Execução conjunta | 198 testes, 0 falhas, 0 erros e 0 ignorados |
| JaCoCo da classe (execução conjunta) | 52/52 branches (100%); 410/415 instruções; 87/88 linhas |
| PIT da classe | 42/43 mortos (98%); Test Strength 42/42 (100%) |

O [PIT após a refatoração](../metricas/pit/NotaFiscalItemService-node7/index.html) tem um mutante `NO_COVERAGE` em `buscaItensNota`, sem sobreviventes. Os [registros dos testes](../metricas/sonar/NotaFiscalItemService/verificacao-node7/) preservam a execução. As capturas e medições conjuntas da seção 10.6 continuam identificadas com o commit `20ad85f`; não representam as alterações posteriores do node 7.

A contagem final e a captura Sonar aguardam conferência de Gabriel na sessão autenticada. Os rascunhos de 4.4.2/4.4.3 estão preparados; 4.4.4 depende dessa conferência final.

A análise Sonar da revisão `4a29402` foi submetida em 06/12/2026 com `ANALYSIS SUCCESSFUL` e `BUILD SUCCESS` ([registro](../metricas/sonar/NotaFiscalItemService/analise-node7.txt)). A contagem final e a captura serão conferidas por Gabriel na sessão autenticada. As capturas atualizadas da classe após a refatoração estão em [JaCoCo](../metricas/jacoco/NotaFiscalItemService-node7.png) e [PIT](../metricas/pit/NotaFiscalItemService-node7.png).
