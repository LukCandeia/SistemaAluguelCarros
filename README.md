# 🚗 Sistema Web de Aluguel de Automóveis

> [!NOTE]
> Sistema web para gestão de pedidos de aluguel de automóveis, com cadastro de clientes, agentes (empresas e bancos) e automóveis, além da avaliação financeira dos pedidos e da concessão de contratos de crédito.

<table>
  <tr>
    <td>
      Projeto acadêmico desenvolvido em três sprints evolutivas, combinando modelagem UML e
      implementação de um protótipo funcional em <strong>Java + Spring Boot</strong>, seguindo a
      arquitetura <strong>MVC</strong> e persistindo os dados em <strong>MongoDB</strong>.
      Como diferencial, clientes também podem anunciar os próprios automóveis para aluguel.
    </td>
  </tr>
</table>

---

## 🚧 Status do Projeto

![Status](https://img.shields.io/badge/status-em%20desenvolvimento-yellow)
![Sprint](https://img.shields.io/badge/sprint-1%20%E2%80%94%20modelagem-blue)
![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3-6DB33F?logo=springboot)
![MongoDB](https://img.shields.io/badge/MongoDB-7-47A248?logo=mongodb)

| Sprint | Entregas | Situação |
|---|---|---|
| 1 — Modelagem | Casos de uso, histórias de usuário, diagrama de classes, diagrama de pacotes | ✅ Concluída |
| 2 — Primeiro incremento | Diagramas revisados, diagrama de componentes, estrutura MVC, CRUD de clientes | ⏳ A fazer |
| 3 — Protótipo funcional | Pedidos, avaliação financeira, automóveis, agentes, contrato de crédito | ⏳ A fazer |

---

## 📚 Índice

- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
- [Modelagem UML](#-modelagem-uml)
- [Regras de Negócio](#-regras-de-negócio)
- [Instalação e Execução](#-instalação-e-execução)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
- [Testes](#-testes)
- [Funcionalidades Implementadas e Pendências](#-funcionalidades-implementadas-e-pendências)
- [Documentações Utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Licença](#-licença)

---

## 🔗 Links Úteis

- 📄 [Planejamento do projeto](docs/planejamento.md)
- 📝 [Histórias de usuário](docs/historias-de-usuario.md)
- 📐 [Diagramas UML](docs/uml)

---

## 📝 Sobre o Projeto

O sistema apoia a gestão de pedidos de aluguel de automóveis. Clientes se cadastram,
solicitam o aluguel de veículos e acompanham o status dos pedidos. Agentes, que
representam empresas ou bancos, analisam financeiramente os pedidos e aprovam ou
reprovam cada solicitação. Bancos podem ainda conceder contratos de crédito para
pedidos aprovados.

Além dos automóveis das empresas e bancos, **clientes podem anunciar os próprios
automóveis** no catálogo, que ficam disponíveis para aluguel por outros clientes.

### Perfis de usuário

| Perfil | Responsabilidades |
|---|---|
| **Cliente** | Cadastra-se; mantém seus dados e até 3 vínculos empregatícios; anuncia e gerencia os próprios automóveis; cria, consulta, edita e cancela os próprios pedidos; confirma a execução de pedidos aprovados. |
| **Agente** (Empresa ou Banco) | Cadastra-se; gerencia os automóveis da instituição; consulta pedidos pendentes; registra avaliações financeiras. Agentes do tipo **Banco** também concedem contratos de crédito. |

O acesso ao sistema exige cadastro prévio. Não há painel administrativo (fora do escopo).

### Dados mínimos do agente

Nome, CNPJ, endereço, telefone, tipo (`EMPRESA` ou `BANCO`), e-mail e senha.

### Status do pedido

| Status | Significado |
|---|---|
| `EM_ANALISE` | Pedido criado pelo cliente e aguardando avaliação. |
| `APROVADO` | Pedido aprovado financeiramente pelo agente. |
| `REPROVADO` | Pedido recusado na análise financeira. |
| `CANCELADO` | Pedido cancelado pelo cliente. |
| `CONTRATO_EM_EXECUCAO` | Pedido aprovado e confirmado para execução do contrato. |

Transições permitidas: `EM_ANALISE → APROVADO | REPROVADO | CANCELADO` e
`APROVADO → CONTRATO_EM_EXECUCAO | CANCELADO`. Os demais status são finais.

---

## ✨ Funcionalidades Principais

- 🔐 Cadastro e autenticação com perfis Cliente e Agente
- 👤 CRUD de clientes, com até 3 vínculos empregatícios e rendimentos
- 🏦 Cadastro de agentes do tipo Empresa ou Banco
- 🚙 CRUD de automóveis, com proprietário cliente, empresa ou banco
- 📋 Criação, edição, cancelamento e consulta de pedidos de aluguel
- 🕓 Histórico de status dos pedidos
- 💰 Avaliação financeira de pedidos por agentes
- 📑 Contrato de crédito concedido por bancos

---

## 🛠 Tecnologias Utilizadas

### Front-end

- **Thymeleaf** (renderização no servidor)
- **Bootstrap 5**

### Back-end

- **Java 21**
- **Spring Boot 3** (Spring Web MVC)
- **Spring Security** (autenticação por formulário e BCrypt)
- **Spring Data MongoDB**
- **Bean Validation / Hibernate Validator**
- **Maven** (com Maven Wrapper)

### Banco de dados

- **MongoDB**

### Testes

- **JUnit 5**
- **Mockito**

### Modelagem

- **PlantUML**

---

## 🏗 Arquitetura

O sistema segue a arquitetura **MVC** organizada em camadas:

```
View (Thymeleaf) → Controller → Service → Repository → MongoDB
```

| Camada | Responsabilidade |
|---|---|
| `view` | Templates Thymeleaf que exibem os dados e os formulários. |
| `controller` | Recebe as requisições HTTP, aciona os serviços e escolhe a view. |
| `dto` | Objetos de formulário com validação de entrada. |
| `service` | Regras de negócio (vínculos, transições de status, conflito de períodos, permissões). |
| `repository` | Acesso ao MongoDB via Spring Data. |
| `model` | Documentos do MongoDB e enums do domínio. |
| `security` | Autenticação e autorização por perfil. |

### Decisões de modelagem

- **Empresas e bancos são agentes.** O proprietário do automóvel é uma referência
  polimórfica (`tipo` + `referenciaId`), apontando para um cliente ou um agente.
- **A avaliação financeira é embutida no pedido**, por ser uma relação 1:1 sempre lida
  junto com ele.
- **O contrato de crédito é uma coleção própria**, por ser opcional e ter ciclo de vida
  independente.
- **O pedido guarda um histórico de status**, permitindo ao cliente acompanhar sua evolução.

---

## 📐 Modelagem UML

Os diagramas são escritos em PlantUML e versionados por sprint, preservando a evolução
do modelo.

| Diagrama | Sprint 1 |
|---|---|
| Casos de Uso | [casos-de-uso.puml](docs/uml/sprint1/casos-de-uso.puml) |
| Classes | [classes.puml](docs/uml/sprint1/classes.puml) |
| Pacotes | [pacotes.puml](docs/uml/sprint1/pacotes.puml) |

As histórias de usuário estão em [docs/historias-de-usuario.md](docs/historias-de-usuario.md).

---

## 📏 Regras de Negócio

1. Apenas usuários cadastrados e autenticados utilizam o sistema.
2. Um cliente cria, edita, consulta e cancela apenas os próprios pedidos.
3. Um pedido só pode ser editado enquanto estiver `EM_ANALISE`.
4. Um pedido cancelado não pode ser aprovado nem colocado em execução.
5. Apenas agentes realizam avaliações financeiras, e a avaliação registra o agente responsável.
6. Um cliente possui no máximo três vínculos de empregador/rendimento.
7. Um contrato de crédito só pode ser concedido por um agente do tipo Banco, para um pedido aprovado.
8. Todo automóvel possui um proprietário identificado: cliente, empresa ou banco.
9. Um cliente gerencia apenas os próprios automóveis; um agente, os da sua instituição.
10. Um cliente não pode alugar o próprio automóvel.
11. Um automóvel indisponível não pode receber novos pedidos.
12. Não pode haver dois pedidos ativos para o mesmo automóvel com períodos sobrepostos.
13. Um automóvel com pedido ativo não pode ser excluído.
14. A data de fim deve ser posterior à data de início, e o início não pode estar no passado.

---

## 🔧 Instalação e Execução

> A definir na Sprint 2, junto com a estrutura inicial da aplicação.

### Pré-requisitos

- Java 21 ou superior
- MongoDB 7 (local ou via Docker)

---

## 📂 Estrutura de Pastas

```
.
├── docs/
│   ├── planejamento.md          # Planejamento consolidado do projeto
│   ├── historias-de-usuario.md  # Histórias de usuário
│   └── uml/
│       └── sprint1/             # Diagramas da Sprint 1 (PlantUML)
└── README.md
```

---

## 🎥 Demonstração

> A definir na Sprint 3, com capturas de tela do protótipo funcional.

---

## 🧪 Testes

> A definir na Sprint 2.

---

## ✅ Funcionalidades Implementadas e Pendências

| Funcionalidade | Situação |
|---|---|
| Modelagem UML da Sprint 1 | ✅ Concluída |
| Histórias de usuário | ✅ Concluída |
| CRUD de clientes | ⏳ Pendente |
| Autenticação e perfis | ⏳ Pendente |
| CRUD de agentes | ⏳ Pendente |
| CRUD de automóveis | ⏳ Pendente |
| Pedidos de aluguel | ⏳ Pendente |
| Avaliação financeira | ⏳ Pendente |
| Contrato de crédito | ⏳ Pendente |

---

## 🔗 Documentações Utilizadas

- [Spring Boot](https://docs.spring.io/spring-boot/)
- [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/)
- [Spring Security](https://docs.spring.io/spring-security/reference/)
- [Thymeleaf](https://www.thymeleaf.org/documentation.html)
- [MongoDB](https://www.mongodb.com/docs/)
- [PlantUML](https://plantuml.com/)

---

## 👥 Autores

| Nome | GitHub | LinkedIn | E-mail |
|---|---|---|---|
| Lukas Candeia | [@LukCandeia](https://github.com/LukCandeia) | _a preencher_ | _a preencher_ |

---

## 📄 Licença

Projeto desenvolvido para fins acadêmicos.
