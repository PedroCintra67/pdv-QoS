# Trabalho COS482 — Qualidade de Software (2026.2)

Fork de [repo-software-testing-courses/pdv](https://github.com/repo-software-testing-courses/pdv).

## Entrega 2

| Artefato | Link |
|---|---|
| Relatório Geral | [Google Docs](https://docs.google.com/document/d/1g6ThHrFp_ZEq-zdRC6SmPyf9lSO61XXI3qR9TqQM0Ts/edit?tab=t.rhs25j12ut68) |
| Relatório de qualidade (ISO/IEC 25010) | [Google Docs](https://docs.google.com/document/d/1g6ThHrFp_ZEq-zdRC6SmPyf9lSO61XXI3qR9TqQM0Ts/edit?tab=t.0) |
| Relatório de inspeção (SonarQube) | [Google Docs](https://docs.google.com/document/d/1g6ThHrFp_ZEq-zdRC6SmPyf9lSO61XXI3qR9TqQM0Ts/edit?tab=t.1yxrv4kn09x2) |
| Plano de Teste (IEEE 829), atualizado | [Google Docs](https://docs.google.com/document/d/1g6ThHrFp_ZEq-zdRC6SmPyf9lSO61XXI3qR9TqQM0Ts/edit?tab=t.11o8mi7bfx0n) |
| Testes de unidade | [src/test/java](src/test/java) |
| Testes de integração (MySQL do Docker) | [CaixaService](src/test/java/net/originmobi/pdv/service/CaixaServiceIntegrationTest.java), [CaixaLancamentoService](src/test/java/net/originmobi/pdv/service/CaixaLancamentoServiceIntegrationTest.java), [RecebimentoService](src/test/java/net/originmobi/pdv/service/RecebimentoServiceIntegrationTest.java), [NotaFiscalItemService](src/test/java/net/originmobi/pdv/service/notafiscal/NotaFiscalItemServiceIntegrationTest.java), [VendaService](src/test/java/net/originmobi/pdv/service/VendaServiceIntegrationTest.java), [resultado da NotaFiscalItemService](metricas/integracao/NotaFiscalItemService/resultado.txt) |
| Testes de sistema (E2E, Selenium) | [src/test/java/net/originmobi/pdv/e2e](src/test/java/net/originmobi/pdv/e2e), [evidências do cadastro de produtos](metricas/e2e/produtos) |
| Cobertura JaCoCo das cinco classes, antes e depois | [antes: fc0c852](metricas/jacoco/antes/index.html), [depois: a482559](metricas/jacoco/depois/index.html), [resumo dos quatro serviços](metricas/jacoco/grupo-depois-servicos.png), [resumo da NotaFiscalItemService](metricas/jacoco/grupo-depois-notafiscal.png) |
| Escore de mutação (PIT), antes e depois | [antes](metricas/pit/escore-de-mutacao-antes.png), [depois](metricas/pit/escore-de-mutacao.png), [relatório das cinco classes: snapshot 20ad85f](metricas/pit/grupo-depois/index.html), [NotaFiscalItemService após a inspeção: revisão 4a29402](metricas/pit/NotaFiscalItemService-depois/index.html), [captura da NotaFiscalItemService](metricas/pit/escore-de-mutacao-depois-notafiscal.png) |
| Issues do SonarQube, antes e depois | [CaixaService](metricas/sonar/CaixaService/CaixaService-issues.md), [CaixaLancamentoService](metricas/sonar/CaixaLancamentoService/CaixaLancamentoService-issues.md), [RecebimentoService](metricas/sonar/RecebimentoService/RecebimentoService-issues.md), [NotaFiscalItemService](metricas/sonar/NotaFiscalItemService/NotaFiscalItemService-issues.md), [VendaService](metricas/sonar/VendaService/VendaService-issues.md) |
| Defeitos reportados | [Issues](https://github.com/drbarros2004/pdv-QoS/issues) |

## Entrega 1

| Artefato | Link |
|---|---|
| Plano de Teste (IEEE 829) | [Google Docs](https://docs.google.com/document/d/1MENsC4y9bwNVXcliehmjZG5cn4AUcddNN_FSasJhsMM/edit?tab=t.0) |
| Casos de teste manuais (todos) | [Google Sheets](https://docs.google.com/spreadsheets/d/1Cty37931EZiXMWSM4s3-YRMZzpC-lXd195lgLeqfwbk/edit?usp=sharing) |
| Execuções no TestLink (1 cenário por funcionalidade, prints + PDF) | [testlink_evidences/](testlink_evidences/) |
| Complexidade ciclomática (PMD) | [metricas/pmd/pmd.txt](metricas/pmd/pmd.txt) |

## Guias do grupo

| Artefato | Link |
|---|---|
| Setup do ambiente / guia da Entrega 1 | [docs/ENTREGA1.md](docs/ENTREGA1.md) |
| Guia da Entrega 2 | [docs/ENTREGA2.md](docs/ENTREGA2.md) |
| Código-fonte original (fork) | [src/](src/) |

## Integrantes

| Nome | GitHub | Teste unitário (classe) | Testes manuais (funcionalidade) | Cenário no TestLink |
|---|---|---|---|---|
| Daniel Barros | [@drbarros2004](https://github.com/drbarros2004) | [CaixaService](src/test/java/net/originmobi/pdv/service/CaixaServiceTest.java) | Abertura e fechamento de caixa | [daniel_barros/](testlink_evidences/daniel_barros/) |
| Bernardo Pozzato | [@bepo7](https://github.com/bepo7) | [RecebimentoService](src/test/java/net/originmobi/pdv/service/RecebimentoServiceTest.java) | Cadastro de pessoas | [Bernardo Pozzato/](testlink_evidences/Bernardo%20Pozzato/) |
| Guilherme Hu | [@guilherme-hu](https://github.com/guilherme-hu) | [CaixaLancamentoService](src/test/java/net/originmobi/pdv/service/CaixaLancamentoServiceTest.java) | Suprimento e retirada de caixa | [Guilherme Hu/](testlink_evidences/Guilherme%20Hu/) |
| Gabriel Schmitz | [@gabrielxmit10](https://github.com/gabrielxmit10) | [NotaFiscalItemService](src/test/java/net/originmobi/pdv/service/notafiscal/NotaFiscalItemServiceTest.java) | Cadastro e edição de produtos | [Gabriel Schmitz/](testlink_evidences/Gabriel%20Schmitz/) |
| Pedro Cintra | [@PedroCintra67](https://github.com/PedroCintra67) | [VendaService](src/test/java/net/originmobi/pdv/service/VendaServiceTest.java) | Fechamento de venda | [Pedro Cintra/](testlink_evidences/Pedro%20Cintra/) |

Cada integrante projetou e executou os casos de teste manuais da sua funcionalidade na
[planilha](https://docs.google.com/spreadsheets/d/1Cty37931EZiXMWSM4s3-YRMZzpC-lXd195lgLeqfwbk/edit?usp=sharing)
(uma aba por funcionalidade). Um desses casos foi também registrado e executado no TestLink.

## Como rodar

Precisa apenas do **Docker Desktop** — não instale Java, Maven nem MySQL.
Com o Docker Desktop aberto, na raiz do projeto:

```sh
docker compose up -d                          # sobe app + banco
docker compose logs -f pdv-app                # acompanha até "Started PdvApplication"
```

A aplicação sobe em <http://localhost:8080> — usuário `gerente`, senha `123`.
A primeira execução leva alguns minutos (baixa a imagem e as dependências Maven).

Testes: `docker compose run --rm pdv-app mvn test`

Todos os comandos e detalhes em [docs/ENTREGA1.md](docs/ENTREGA1.md) e [docs/ENTREGA2.md](docs/ENTREGA2.md).

---

## Sobre o sistema

Sistema de ERP web (PDV) desenvolvido em Java com Spring Framework.

### Recursos

- Cadastro de produtos / clientes / fornecedores
- Controle de estoque
- Gerenciar comandas
- Realizar venda
- Controle de fluxo de caixa
- Controle de pagar e receber
- Venda com cartões
- Gerenciar permissões de usuários por grupos
- Cadastrar novas formas de pagamento
- Relatórios

### Tecnologias

Java 8 · Spring Boot 2.0 · Spring Security · Thymeleaf 3 · Hibernate/JPA · Flyway · MySQL 8 · JasperReports
