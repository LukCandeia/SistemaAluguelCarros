# Histórias de Usuário — Sprint 1

Formato: *Como [perfil], quero [ação], para [benefício].*

## Comum

**HU01 — Autenticação**
Como usuário cadastrado, quero entrar com e-mail e senha, para acessar as funções do meu perfil.
- Credenciais inválidas exibem mensagem de erro.
- Páginas internas redirecionam visitantes não autenticados para o login.

**HU02 — Consultar catálogo**
Como usuário, quero ver os automóveis disponíveis para aluguel, para escolher um veículo.
- Lista apenas automóveis com `disponivelParaAluguel = true`.
- Exibe marca, modelo, ano e tipo de proprietário.

## Cliente

**HU03 — Cadastro de cliente**
Como visitante, quero me cadastrar como cliente, para poder usar o sistema.
- Campos obrigatórios: nome, CPF, RG, endereço, profissão, e-mail e senha.
- CPF e e-mail são únicos.

**HU04 — Manter dados e vínculos**
Como cliente, quero editar meus dados e vínculos empregatícios, para manter meu cadastro atualizado.
- Aceita até 3 vínculos (entidade e rendimento); um 4º é rejeitado com mensagem.
- Rendimento deve ser positivo.

**HU05 — Excluir conta**
Como cliente, quero excluir meu cadastro, para encerrar o uso do sistema.
- Não é permitido excluir com pedidos ativos.

**HU06 — Anunciar automóvel**
Como cliente, quero cadastrar meu automóvel para aluguel, para que outros clientes possam alugá-lo.
- Campos: marca, modelo, ano, placa, matrícula.
- Proprietário é definido automaticamente como o cliente logado.

**HU07 — Gerenciar meus automóveis**
Como cliente, quero editar, desativar ou excluir meus automóveis, para controlar meus anúncios.
- Só vejo e altero os meus automóveis.
- Automóvel com pedido ativo não pode ser excluído.

**HU08 — Criar pedido**
Como cliente, quero solicitar o aluguel de um automóvel em um período, para usar o veículo.
- Pedido nasce com status `EM_ANALISE` e data de criação.
- Não posso alugar meu próprio automóvel.
- Período não pode sobrepor outro pedido ativo do mesmo automóvel.

**HU09 — Consultar pedidos**
Como cliente, quero ver meus pedidos e o histórico de status, para acompanhar a solicitação.
- Lista apenas os meus pedidos, com status atual e parecer, se houver.

**HU10 — Editar pedido**
Como cliente, quero alterar o período de um pedido, para corrigir datas.
- Permitido apenas com status `EM_ANALISE`.

**HU11 — Cancelar pedido**
Como cliente, quero cancelar um pedido, para desistir do aluguel.
- Permitido nos status `EM_ANALISE` ou `APROVADO`.
- Pedido cancelado não pode mais ser aprovado nem executado.

**HU12 — Confirmar execução**
Como cliente, quero confirmar um pedido aprovado, para iniciar o contrato.
- Status muda de `APROVADO` para `CONTRATO_EM_EXECUCAO`.

## Agente

**HU13 — Cadastro de agente**
Como representante de empresa ou banco, quero me cadastrar como agente, para analisar pedidos.
- Campos: nome, CNPJ, endereço, telefone, tipo (EMPRESA/BANCO), e-mail e senha.
- CNPJ é único.

**HU14 — Gerenciar frota**
Como agente, quero cadastrar, editar e excluir automóveis da minha instituição, para disponibilizá-los no catálogo.
- Proprietário é a instituição do agente.

**HU15 — Listar pedidos pendentes**
Como agente, quero ver os pedidos em análise, para priorizar avaliações.
- Exibe cliente, renda total, automóvel e período.

**HU16 — Avaliar pedido**
Como agente, quero registrar um parecer financeiro, para aprovar ou reprovar o pedido.
- Registra agente, data, parecer e observação obrigatória.
- Status do pedido é atualizado para `APROVADO` ou `REPROVADO`.
- Apenas pedidos `EM_ANALISE` podem ser avaliados.

**HU17 — Conceder contrato de crédito**
Como agente do tipo banco, quero associar um contrato de crédito a um pedido aprovado, para financiar o aluguel.
- Campos: valor financiado, prazo em meses, taxa de juros; situação inicial `ATIVO`.
- Agente do tipo empresa não tem acesso (403).
