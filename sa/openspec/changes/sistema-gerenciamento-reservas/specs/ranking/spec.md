## ADDED Requirements

### Requirement: RF07 — Ranking
A listagem de recursos SHALL ordenar os recursos pela quantidade de reservas não canceladas de todos os colaboradores.

#### Scenario: Ordenação
- **GIVEN** recursos com reservas ativas, canceladas ou sem reservas
- **WHEN** o usuário consultar a lista
- **THEN** o sistema SHALL ordenar pela contagem decrescente das reservas não canceladas, inclusive futuras, e desempatar pela descrição

#### Scenario: Atualização
- **GIVEN** um cadastro ou um cancelamento confirmado
- **WHEN** a listagem for consultada novamente
- **THEN** o sistema SHALL recalcular a ordem com os dados atuais
