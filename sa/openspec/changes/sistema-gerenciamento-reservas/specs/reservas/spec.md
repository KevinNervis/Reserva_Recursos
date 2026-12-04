## ADDED Requirements

### Requirement: RF04 — Gerenciamento de reservas
O sistema SHALL registrar, listar, detalhar e cancelar reservas.

#### Scenario: Cadastro e visualização
- **GIVEN** um usuário autenticado, um colaborador e um recurso cadastrados e um intervalo futuro livre
- **WHEN** a reserva for enviada
- **THEN** o sistema SHALL registrar a reserva e disponibilizá-la para listagem e visualização

#### Scenario: Intervalo inválido
- **GIVEN** dados obrigatórios ausentes, IDs inexistentes, início que já passou, intervalo fora das 08h às 18h ou fim igual ou anterior ao início
- **WHEN** a reserva for enviada
- **THEN** o sistema SHALL rejeitar o cadastro

#### Scenario: Sobreposição
- **GIVEN** uma reserva não cancelada no mesmo recurso e dia
- **WHEN** outro pedido sobrepuser o intervalo
- **THEN** o sistema SHALL rejeitar o pedido, inclusive se as duas requisições forem concorrentes

#### Scenario: Intervalos livres
- **GIVEN** uma reserva cancelada, um recurso distinto ou um intervalo apenas consecutivo
- **WHEN** um novo pedido válido for enviado
- **THEN** o sistema SHALL permitir o cadastro

#### Scenario: Cancelamento futuro
- **GIVEN** uma reserva não cancelada que ainda não começou
- **WHEN** o usuário confirmar o cancelamento com ou sem observação
- **THEN** o sistema SHALL registrar a data do cancelamento e preservar o histórico; o horário SHALL voltar a ficar disponível

#### Scenario: Cancelamento inválido
- **GIVEN** uma reserva já iniciada ou cancelada
- **WHEN** o usuário solicitar o cancelamento
- **THEN** o sistema SHALL recusar a operação
