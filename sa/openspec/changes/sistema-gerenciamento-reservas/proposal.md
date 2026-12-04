### Objetivo

Desenvolver um sistema web interno para gerenciamento de reservas de espaços e equipamentos de uma organização, utilizando Java Spring Boot, Spring MVC, Thymeleaf e MariaDB.

O sistema deverá possibilitar o gerenciamento de colaboradores e recursos, o registro e cancelamento de reservas, a consulta de agendas e a prevenção de conflitos de horários.

### Escopo

| Requisito | Funcionalidade |
|--------|--------|
| RF01 | CRUD de usuários |
| RF02 | CRUD de recursos |
| RF03 | Consulta de agenda |
| RF04 | Registro, visualização e cancelamento de reservas |
| RF05 | Autenticação por sessão |
| RF06 | Modelo de entidade e relacionamento |
| RF07 | Ranking inteligente de recursos |

### Fora do escopo

- Dashboard.
- API REST separada.
- PageController.
- Diferentes níveis de permissão.
- Calendário gráfico.
- Cadastro individual de horários dos recursos.
- Integrações externas.
- Alteração ou exclusão de reservas.

### Inovação

Implementar uma listagem inteligente de recursos, ordenada do mais utilizado ao menos utilizado, considerando as reservas realizadas pelos colaboradores de maneira geral.

A classificação utilizará os registros existentes no banco de dados, sem necessidade de criar novas entidades ou atributos.


A aprovação do ranking pelo professor e a conferência dos Anexos 1 e 2 permanecem pendentes.
