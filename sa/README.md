# Sistema de Gerenciamento de Reservas

Aplicação interna para cadastrar colaboradores e recursos, registrar e cancelar reservas e consultar a agenda. A lista de recursos é ordenada pela quantidade de reservas não canceladas, inclusive futuras. Em caso de empate, a descrição define a ordem.

## Requisitos

- JDK 21 ou superior. No IntelliJ IDEA, abra o `pom.xml` como projeto Maven e selecione o JDK do projeto.
- MariaDB em execução e uma base já criada para a aplicação.
- Acesso ao Maven Central na primeira compilação. O Maven Wrapper acompanha o projeto.

## Configuração e execução

1. Confira [application.properties](src/main/resources/application.properties). A configuração atual aponta para `jdbc:mysql://localhost:3306/sa`, com usuário `root` e senha vazia. O Maven fornece o driver indicado no arquivo.
2. A configuração `spring.jpa.hibernate.ddl-auto=update` permite que o Hibernate crie as tabelas na base `sa`. Para apenas verificar as tabelas existentes, use `spring.jpa.hibernate.ddl-auto=validate`. Em uma base existente, confira as colunas, chaves estrangeiras e restrições únicas com o [MER](docs/mer.md) antes de usar. O projeto não inclui migração do esquema antigo.
3. Defina uma senha para criar a conta inicial em uma base sem usuários. Use o e-mail padrão `teste@reservas.local` ou configure `APP_INITIAL_EMAIL`. A matrícula inicial é `TESTE-001`. A conta é criada uma vez e a senha é gravada com BCrypt. Retire a senha da configuração de execução após a criação.

Exemplo no PowerShell para a primeira execução com o MariaDB local sem senha.

```powershell
$env:APP_INITIAL_PASSWORD = 'ReservasTeste2026!'
.\mvnw.cmd spring-boot:run
```

O valor de `APP_INITIAL_PASSWORD` é um exemplo local. Use a senha que você definiu para entrar em [localhost:8080/login](http://localhost:8080/login). Para iniciar pelo IntelliJ, configure as mesmas variáveis na execução da classe `SaApplication`. Em Linux ou macOS, use `sh ./mvnw spring-boot:run` e configure as variáveis no seu shell.

Todos os usuários autenticados têm as mesmas permissões. As datas e horas usam o fuso da JVM do servidor. Para fixar o fuso de Brasília, adicione `-Duser.timezone=America/Sao_Paulo` às opções da JVM.

## Testes

No Windows, execute `.\mvnw.cmd clean verify`. Em Linux ou macOS, execute `sh ./mvnw clean verify`. A suíte usa H2 em memória e testa o fluxo MVC com Thymeleaf, sessão e CSRF, formulários PUT/DELETE, unicidade, exclusão protegida, agenda, horários, duas reservas concorrentes para o mesmo recurso, cancelamento e ranking. O H2 em modo de compatibilidade não substitui uma validação no MariaDB. Nenhum teste acessa a base configurada para execução normal.

## Documentação e pendências

- [MER](docs/mer.md)
- [Proposta](openspec/changes/sistema-gerenciamento-reservas/proposal.md), [design](openspec/changes/sistema-gerenciamento-reservas/design.md), [especificações RF01–RF07](openspec/changes/sistema-gerenciamento-reservas/specs/) e [tarefas](openspec/changes/sistema-gerenciamento-reservas/tasks.md)
- Os Anexos 1 e 2 não estavam disponíveis para conferência. A aprovação do ranking como inovação permanece pendente com o professor.

