## ADDED Requirements

### Requirement: RF03 — Consulta de agenda
O sistema SHALL consultar os horários reservados de um recurso em uma data.

#### Scenario: Agenda com reservas
- **GIVEN** um recurso e uma data selecionados
- **WHEN** a consulta for realizada
- **THEN** o sistema SHALL listar as reservas não canceladas em ordem de início

#### Scenario: Agenda sem reservas
- **GIVEN** um recurso sem reservas não canceladas no dia
- **WHEN** a consulta for realizada
- **THEN** o sistema SHALL informar que o recurso está disponível das 08h às 18h
