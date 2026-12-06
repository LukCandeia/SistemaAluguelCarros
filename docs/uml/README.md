# Diagramas UML

Os diagramas são escritos em [PlantUML](https://plantuml.com/) e versionados por sprint,
preservando a evolução do modelo.

## Sprint 1 — Modelagem inicial

Casos de uso, classes e pacotes.

## Sprint 2 — Revisão e primeiro incremento

- **Classes:** `Cliente` passa a expor a constante `MAX_EMPREGOS` (limite de 3 vínculos);
  a operação `adicionarEmprego` foi removida, pois a validação dos vínculos ficou
  centralizada no `ClienteService`.
- **Pacotes:** inclusão do pacote `exception` (`RegraNegocioException`,
  `RecursoNaoEncontradoException`), usado pelos serviços e tratado pelos controllers.
- **Componentes (novo):** visão dos componentes da aplicação Spring Boot implementados
  no primeiro incremento (CRUD de clientes) e sua comunicação com o MongoDB.
- **Casos de uso:** sem alterações.
