## ADDED Requirements

### Requirement: RF01 — Gerenciamento de usuários
Usuários autenticados SHALL poder cadastrar, listar, editar e excluir usuários mediante as regras de validação.

#### Scenario: Cadastro válido
- **GIVEN** um nome, um e-mail válido, uma matrícula única e uma senha com pelo menos cinco caracteres
- **WHEN** o cadastro for enviado
- **THEN** o usuário SHALL ser registrado com a senha gravada em BCrypt

#### Scenario: Validação de cadastro
- **GIVEN** um cadastro com nome ou matrícula em branco, e-mail inválido, e-mail ou matrícula repetidos, ou senha vazia ou curta
- **WHEN** o formulário for enviado
- **THEN** o sistema SHALL recusar o cadastro e mostrar a validação

#### Scenario: Edição
- **GIVEN** um usuário existente
- **WHEN** o formulário for enviado com dados válidos e sem nova senha
- **THEN** o sistema SHALL manter a senha anterior e atualizar os demais dados; e-mail e matrícula de outra pessoa SHALL ser recusados

#### Scenario: Exclusão protegida
- **GIVEN** um usuário com reserva de qualquer situação ou o usuário da própria sessão
- **WHEN** a exclusão for solicitada
- **THEN** o sistema SHALL recusar a exclusão

#### Scenario: Exclusão permitida
- **GIVEN** um usuário sem reservas e diferente do usuário da sessão
- **WHEN** a exclusão for confirmada
- **THEN** o sistema SHALL excluir o usuário
