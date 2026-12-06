# Planejamento — Sistema Web de Aluguel de Automóveis

## 1. Stack

| Camada | Tecnologia |
|---|---|
| Linguagem / build | Java 21 + Maven |
| Framework | Spring Boot 4 (Spring Web MVC) |
| View | Thymeleaf + Bootstrap 5 (renderização no servidor) |
| Persistência | MongoDB + Spring Data MongoDB |
| Segurança | Spring Security (form login, BCrypt, `ROLE_CLIENTE`, `ROLE_AGENTE`) |
| Validação | Bean Validation / Hibernate Validator |
| Testes | JUnit 5, Mockito, Testcontainers (MongoDB) |
| Ambiente | Docker Compose (MongoDB) |
| UML | PlantUML (`docs/uml/sprintN/*.puml`) |

## 2. Arquitetura (MVC em camadas)

```
src/main/java/br/com/aluguel/
├── config/        # configuração geral, seed
├── security/      # Spring Security, UserDetailsService
├── controller/    # Controllers MVC (recebem requisição, escolhem a view)
├── service/       # Regras de negócio
├── repository/    # Interfaces Spring Data MongoDB
├── model/         # Documentos e enums
└── dto/           # Formulários com validação
src/main/resources/templates/   # Views Thymeleaf
docs/uml/sprint1|sprint2|sprint3/
```

Fluxo: `View → Controller → Service → Repository → MongoDB`. Regras de negócio
ficam somente na camada `service`.

## 3. Perfis

| Perfil | Responsabilidades |
|---|---|
| Cliente | Cadastra-se; mantém seus dados e vínculos (até 3); anuncia e gerencia os próprios automóveis; cria, consulta, edita e cancela os próprios pedidos; confirma execução de pedido aprovado. |
| Agente (Empresa ou Banco) | Cadastra-se; gerencia os automóveis da instituição; consulta pedidos pendentes; registra avaliação financeira. Banco também concede contrato de crédito. |

Painel administrativo: fora do escopo (dispensado pela especificação). Pendência futura
possível: moderação de anúncios e bloqueio de usuários.

## 4. Modelo de domínio

- **Usuario**: email, senhaHash, perfil (`CLIENTE` | `AGENTE`).
- **Cliente**: usuario, nome, cpf, rg, endereco, profissao, empregos (máx. 3: entidade, rendimento).
- **Agente**: usuario, nome, cnpj, endereco, telefone, tipo (`EMPRESA` | `BANCO`).
- **Automovel**: marca, modelo, ano, placa, matricula, proprietario (tipo `CLIENTE` | `EMPRESA` | `BANCO` + id), disponivelParaAluguel.
- **Pedido**: cliente, automovel, dataInicio, dataFim, dataCriacao, status, agenteResponsavel, avaliacao (embutida), historicoStatus.
- **AvaliacaoFinanceira** (embutida): agente, dataAnalise, parecer (`APROVADO` | `REPROVADO`), observacao.
- **ContratoCredito**: pedido, banco, valorFinanciado, prazoMeses, taxaJurosMensal, situacao (`ATIVO` | `QUITADO` | `INADIMPLENTE`).

Decisões: empresa e banco são agentes (proprietário polimórfico); avaliação é embutida
no pedido (1:1); contrato é coleção própria (opcional e com ciclo de vida próprio).

## 5. Status do pedido

| Status | Significado | Transições permitidas |
|---|---|---|
| EM_ANALISE | Criado, aguardando avaliação | APROVADO, REPROVADO, CANCELADO |
| APROVADO | Aprovado pelo agente | CONTRATO_EM_EXECUCAO, CANCELADO |
| REPROVADO | Recusado na análise | — (final) |
| CANCELADO | Cancelado pelo cliente | — (final) |
| CONTRATO_EM_EXECUCAO | Confirmado para execução | — (final) |

## 6. Regras de negócio

1. Apenas usuários cadastrados e autenticados utilizam o sistema.
2. Cliente cria, edita, consulta e cancela apenas os próprios pedidos.
3. Pedido só pode ser editado enquanto `EM_ANALISE`.
4. Pedido cancelado não pode ser aprovado nem colocado em execução.
5. Apenas agentes realizam avaliações financeiras; a avaliação registra o agente.
6. Cliente possui no máximo três vínculos empregador/rendimento.
7. Contrato de crédito só pode ser concedido por agente do tipo BANCO e para pedido aprovado.
8. Automóvel deve possuir proprietário identificado: cliente, empresa ou banco.
9. Cliente gerencia apenas os próprios automóveis; agente, os da sua instituição.
10. Cliente não pode alugar o próprio automóvel.
11. Automóvel indisponível não pode receber novos pedidos.
12. Não pode haver dois pedidos ativos (EM_ANALISE, APROVADO, CONTRATO_EM_EXECUCAO) para o mesmo automóvel com períodos sobrepostos.
13. Automóvel com pedido ativo não pode ser excluído.
14. Data de fim do período deve ser posterior à data de início, e o início não pode estar no passado.

## 7. Roteiro por sprint

| Sprint | Entregas |
|---|---|
| 1 | Casos de uso, histórias de usuário, diagrama de classes, diagrama de pacotes (`docs/uml/sprint1`) |
| 2 | Diagramas revisados, diagrama de componentes, projeto Spring Boot MVC, MongoDB, CRUD de clientes |
| 3 | Autenticação/perfis, automóveis, pedidos, avaliação, status, agentes, contrato, seed, diagramas finais, README |

Extensão opcional (se houver tempo): aceite do pedido pelo proprietário cliente,
com status `AGUARDANDO_PROPRIETARIO`.
