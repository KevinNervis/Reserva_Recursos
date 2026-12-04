## ADDED Requirements

### Requirement: RF05 — Autenticação
O sistema SHALL autenticar por e-mail e senha usando Spring Security, BCrypt, sessão e proteção CSRF.

#### Scenario: Login válido
- **GIVEN** uma conta válida
- **WHEN** o usuário enviar as credenciais corretas
- **THEN** o sistema SHALL abrir uma sessão e redirecionar para a listagem de recursos

#### Scenario: Acesso sem credenciais válidas
- **GIVEN** um visitante não autenticado
- **WHEN** o visitante tentar acessar uma página protegida ou informar uma credencial inválida
- **THEN** o sistema SHALL redirecionar para o login e indicar erro em caso de login inválido

#### Scenario: Proteção e logout
- **GIVEN** uma sessão autenticada
- **WHEN** o usuário enviar uma escrita sem CSRF ou pedir logout com CSRF válido
- **THEN** o sistema SHALL bloquear a escrita sem token e encerrar a sessão após logout válido
