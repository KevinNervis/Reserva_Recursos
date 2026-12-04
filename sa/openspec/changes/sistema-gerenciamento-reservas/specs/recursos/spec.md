## ADDED Requirements

### Requirement: RF02 — Gerenciamento de recursos
O sistema SHALL gerenciar espaços e equipamentos, com funcionamento diário das 08h às 18h.

#### Scenario: Cadastro e edição
- **GIVEN** uma descrição preenchida e um tipo ESPACO ou EQUIPAMENTO
- **WHEN** a operação for enviada
- **THEN** o sistema SHALL salvar o recurso e listá-lo; descrição vazia ou tipo ausente SHALL impedir a operação

#### Scenario: Exclusão protegida
- **GIVEN** um recurso com reserva ativa ou cancelada
- **WHEN** a exclusão for solicitada
- **THEN** o sistema SHALL preservar o recurso e o histórico

#### Scenario: Exclusão permitida
- **GIVEN** um recurso sem reservas
- **WHEN** a exclusão for confirmada
- **THEN** o sistema SHALL excluir o recurso
