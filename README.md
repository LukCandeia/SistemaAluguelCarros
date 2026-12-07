# Locar: Sistema Web de Aluguel de Automóveis

> [!NOTE]
> Sistema web para gestão de pedidos de aluguel de automóveis, com cadastro de clientes, agentes (empresas e bancos) e automóveis, além da avaliação financeira dos pedidos e da concessão de contratos de crédito.

**Demonstração online:** [locar-vg5r.onrender.com](https://locar-vg5r.onrender.com). Entre com `ana@exemplo.com` e a senha `senha123`
(outros usuários na seção [Demonstração](#demonstração)).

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

## Status do Projeto

![Status](https://img.shields.io/badge/status-conclu%C3%ADdo-brightgreen)
![Sprint](https://img.shields.io/badge/sprint-3%20%E2%80%94%20prot%C3%B3tipo%20funcional-blue)
![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4-6DB33F?logo=springboot)
![MongoDB](https://img.shields.io/badge/MongoDB-7-47A248?logo=mongodb)
[![Deploy](https://img.shields.io/badge/deploy-Render-46E3B7?logo=render)](https://locar-vg5r.onrender.com)

| Sprint | Entregas | Situação |
|---|---|---|
| 1 — Modelagem | Casos de uso, histórias de usuário, diagrama de classes, diagrama de pacotes | Concluída |
| 2 — Primeiro incremento | Diagramas revisados, diagrama de componentes, estrutura MVC, CRUD de clientes | Concluída |
| 3 — Protótipo funcional | Pedidos, avaliação financeira, automóveis, agentes, contrato de crédito, diagramas finais e de estados | Concluída |

---

## Índice

- [Links Úteis](#links-úteis)
- [Sobre o Projeto](#sobre-o-projeto)
- [Funcionalidades Principais](#funcionalidades-principais)
- [Tecnologias Utilizadas](#tecnologias-utilizadas)
- [Arquitetura](#arquitetura)
- [Modelagem UML](#modelagem-uml)
- [Regras de Negócio](#regras-de-negócio)
- [Instalação e Execução](#instalação-e-execução)
- [Deploy](#deploy)
- [Estrutura de Pastas](#estrutura-de-pastas)
- [Demonstração](#demonstração)
- [Testes](#testes)
- [Funcionalidades Implementadas e Pendências](#funcionalidades-implementadas-e-pendências)
- [Documentações Utilizadas](#documentações-utilizadas)
- [Autores](#autores)
- [Licença](#licença)

---

## Links Úteis

- [Demonstração online](https://locar-vg5r.onrender.com)
- [Planejamento do projeto](docs/planejamento.md)
- [Histórias de usuário](docs/historias-de-usuario.md)
- [Diagramas UML](docs/uml)

---

## Sobre o Projeto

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

## Funcionalidades Principais

- Cadastro e autenticação com perfis Cliente e Agente
- CRUD de clientes, com até 3 vínculos empregatícios e rendimentos
- Cadastro de agentes do tipo Empresa ou Banco
- CRUD de automóveis, com proprietário cliente, empresa ou banco
- Criação, edição, cancelamento e consulta de pedidos de aluguel
- Histórico de status dos pedidos
- Avaliação financeira de pedidos por agentes
- Contrato de crédito concedido por bancos

---

## Tecnologias Utilizadas

### Front-end

- **Thymeleaf** (renderização no servidor)
- **Bootstrap 5**, com tema próprio inspirado na placa Mercosul
- Fontes **Barlow** e **Barlow Condensed**

### Back-end

- **Java 21**
- **Spring Boot 4** (Spring Web MVC)
- **Spring Security** (login por formulário, BCrypt, perfis e CSRF)
- **Spring Data MongoDB**
- **Bean Validation / Hibernate Validator**
- **Maven** (com Maven Wrapper)
- **Docker** (imagem da aplicação) e **Docker Compose** (opcional, para o MongoDB local)

### Banco de dados

- **MongoDB** (local) e **MongoDB Atlas** (demonstração online)

### Hospedagem

- **Render** (plano gratuito, a partir do `Dockerfile`)

### Testes

- **JUnit 5**
- **Mockito**

### Modelagem

- **PlantUML**

---

## Arquitetura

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
| `config` | Relógio injetável (`Clock`) e carga de dados de exemplo. |
| `exception` | Exceções de negócio e de recurso não encontrado. |

### Decisões de modelagem

- **Empresas e bancos são agentes.** O proprietário do automóvel é uma referência
  polimórfica (`tipo` + `referenciaId`), apontando para um cliente ou um agente.
- **A avaliação financeira é embutida no pedido**, por ser uma relação 1:1 sempre lida
  junto com ele.
- **O contrato de crédito é uma coleção própria**, por ser opcional e ter ciclo de vida
  independente.
- **O pedido guarda um histórico de status**, permitindo ao cliente acompanhar sua evolução.
- **O pedido copia o valor da diária** do automóvel no momento da criação, para que uma
  mudança de preço posterior não altere pedidos já feitos. Valor total = diárias x valor da diária.
- **A parcela do contrato usa a Tabela Price:** `PMT = PV * i / (1 - (1 + i)^-n)`, com juros
  zero tratados como divisão simples.

---

## Modelagem UML

Os diagramas são escritos em PlantUML e versionados por sprint, preservando a evolução
do modelo.

| Diagrama | Sprint 1 | Sprint 2 | Sprint 3 |
|---|---|---|---|
| Casos de Uso | [casos-de-uso.puml](docs/uml/sprint1/casos-de-uso.puml) | [casos-de-uso.puml](docs/uml/sprint2/casos-de-uso.puml) | [casos-de-uso.puml](docs/uml/sprint3/casos-de-uso.puml) |
| Classes | [classes.puml](docs/uml/sprint1/classes.puml) | [classes.puml](docs/uml/sprint2/classes.puml) | [classes.puml](docs/uml/sprint3/classes.puml) |
| Pacotes | [pacotes.puml](docs/uml/sprint1/pacotes.puml) | [pacotes.puml](docs/uml/sprint2/pacotes.puml) | [pacotes.puml](docs/uml/sprint3/pacotes.puml) |
| Componentes | — | [componentes.puml](docs/uml/sprint2/componentes.puml) | [componentes.puml](docs/uml/sprint3/componentes.puml) |
| Estados do Pedido | — | — | [estados-pedido.puml](docs/uml/sprint3/estados-pedido.puml) |

Cada `.puml` tem um `.svg` gerado ao lado, que pode ser aberto direto no navegador.

As mudanças entre sprints estão descritas em [docs/uml/README.md](docs/uml/README.md).

As histórias de usuário estão em [docs/historias-de-usuario.md](docs/historias-de-usuario.md).

---

## Regras de Negócio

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

## Instalação e Execução

### Pré-requisitos

- **Java 21** ou superior
- **MongoDB 7** ou superior, instalado localmente **ou** via Docker
- Não é necessário instalar o Maven: o projeto inclui o Maven Wrapper (`mvnw`)

### Banco de dados

**Opção 1 — MongoDB instalado localmente (Windows):**

```powershell
winget install MongoDB.Server
```

O MongoDB passa a rodar como serviço do Windows em `localhost:27017`.

**Opção 2 — Docker:**

```bash
docker compose up -d
```

### Variáveis de ambiente

| Variável | Descrição | Padrão |
|---|---|---|
| `MONGODB_URI` | URI de conexão com o MongoDB | `mongodb://localhost:27017/aluguel_carros` |
| `APP_DADOS_EXEMPLO_HABILITADO` | Cria dados de demonstração com o banco vazio | `true` |
| `PORT` | Porta HTTP (definida automaticamente pela hospedagem) | `8080` |

### Como executar

```bash
# Windows
.\mvnw spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

A aplicação ficará disponível em **http://localhost:8080**.

---

## Deploy

A versão de demonstração usa apenas planos gratuitos:

- **Banco:** MongoDB Atlas, cluster Free (512 MB).
- **Aplicação:** Render, Web Service gratuito a partir do `Dockerfile` do repositório.

Passos:

1. No MongoDB Atlas, crie um cluster Free, um usuário do banco e libere o acesso de rede
   (`0.0.0.0/0`, pois o plano gratuito do Render não tem IP fixo). Copie a URI de conexão.
2. No Render, crie um **Web Service** a partir deste repositório, com runtime **Docker**
   e plano **Free**.
3. Cadastre a variável de ambiente `MONGODB_URI` com a URI do Atlas, incluindo o nome do
   banco: `mongodb+srv://usuario:senha@cluster.../aluguel_carros?retryWrites=true&w=majority`.
4. A cada push na branch `main`, o Render gera uma nova versão automaticamente.

No primeiro acesso, os dados de exemplo são criados no Atlas. A URI nunca deve ser
versionada: ela fica apenas nas variáveis de ambiente do Render.

Limitações do plano gratuito: o serviço é desligado após 15 minutos sem acesso e leva
cerca de um minuto para voltar no acesso seguinte.

---

## Estrutura de Pastas

```
.
├── docs/
│   ├── planejamento.md            # Planejamento consolidado do projeto
│   ├── historias-de-usuario.md    # Histórias de usuário
│   └── uml/                       # Diagramas PlantUML por sprint
├── src/
│   ├── main/
│   │   ├── java/br/com/aluguel/
│   │   │   ├── config/            # Clock e dados de exemplo
│   │   │   ├── controller/        # Controllers MVC
│   │   │   ├── dto/               # Formulários com validação
│   │   │   ├── exception/         # Exceções de negócio
│   │   │   ├── model/             # Documentos MongoDB
│   │   │   ├── repository/        # Repositórios Spring Data
│   │   │   ├── security/          # Spring Security
│   │   │   └── service/           # Regras de negócio
│   │   └── resources/
│   │       ├── templates/         # Views Thymeleaf
│   │       ├── static/            # CSS
│   │       └── application.properties
│   └── test/                      # Testes unitários
├── Dockerfile                     # Imagem da aplicação para o deploy
├── docker-compose.yml             # MongoDB via Docker (opcional)
├── pom.xml
└── README.md
```

---

## Demonstração

A aplicação está publicada em **[locar-vg5r.onrender.com](https://locar-vg5r.onrender.com)**.

> [!NOTE]
> A hospedagem usa o plano gratuito do Render: depois de 15 minutos sem acesso o serviço
> é desligado, e o primeiro acesso seguinte leva cerca de um minuto para carregar.

Na primeira execução com o banco vazio, a aplicação cria automaticamente dados de
exemplo (classe `config/DadosExemplo`): clientes, agentes, automóveis, pedidos em todos
os status e um contrato de crédito. Todos os usuários usam a senha `senha123`.

| E-mail | Perfil | O que mostrar |
|---|---|---|
| `ana@exemplo.com` | Cliente | Pedido aprovado com contrato, pedido cancelado, automóvel próprio anunciado |
| `bruno@exemplo.com` | Cliente | Pedido em análise e pedido reprovado |
| `locadora@exemplo.com` | Agente (Empresa) | Automóveis da empresa, avaliação de pedidos pendentes |
| `banco@exemplo.com` | Agente (Banco) | Concessão e acompanhamento de contratos de crédito |

Para desativar a carga, defina `app.dados-exemplo.habilitado=false` em
`application.properties`. Ela nunca roda se já existir algum usuário no banco.

---

## Testes

Testes unitários das regras de negócio dos serviços e da máquina de estados do pedido,
com **JUnit 5**, **Mockito** e **AssertJ**, além de um teste de carga do contexto Spring
(este exige o MongoDB em execução):

```bash
./mvnw test
```

---

## Funcionalidades Implementadas e Pendências

| Funcionalidade | Situação |
|---|---|
| Modelagem UML da Sprint 1 | Concluída |
| Histórias de usuário | Concluída |
| CRUD de clientes | Concluída |
| Autenticação e perfis | Concluída |
| CRUD de agentes | Concluída |
| CRUD de automóveis | Concluída |
| Pedidos de aluguel | Concluída |
| Avaliação financeira | Concluída |
| Contrato de crédito | Concluída |
| Diagramas finais e diagrama de estados | Concluída |
| Dados de exemplo para demonstração | Concluída |
| Painel administrativo | Fora do escopo |
| Aceite do pedido pelo proprietário do automóvel | Pendente (a avaliação é feita por qualquer agente) |
| Pagamento e devolução do veículo | Pendente |
| Identidade visual das telas | Concluída |
| Deploy (Render + MongoDB Atlas) | Concluída |

---

## Documentações Utilizadas

- [Spring Boot](https://docs.spring.io/spring-boot/)
- [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/)
- [Spring Security](https://docs.spring.io/spring-security/reference/)
- [Thymeleaf](https://www.thymeleaf.org/documentation.html)
- [MongoDB](https://www.mongodb.com/docs/)
- [PlantUML](https://plantuml.com/)

---

## Autores

| Nome | GitHub | E-mail |
|---|---|---|
| Lukas Candeia | [@LukCandeia](https://github.com/LukCandeia) | [Lukasnathan62@gmail.com](mailto:Lukasnathan62@gmail.com) |

---

## Licença

Projeto desenvolvido para fins acadêmicos.
