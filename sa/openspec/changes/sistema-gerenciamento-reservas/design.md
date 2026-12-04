### 2.1 Tecnologias

| Tecnologia | Utilização |
|--------|--------|
| Java 21 | Linguagem de programação |
| Spring Boot | Estrutura do projeto |
| Spring MVC | Controllers e navegação |
| Spring Data JPA | Persistência de dados |
| Spring Security | Autenticação |
| Thymeleaf | Integração entre Java e HTML |
| HTML | Estrutura das páginas |
| CSS | Identidade visual minimalista |
| MariaDB | Banco de dados |
| Maven | Dependências |
| BCrypt | Hash das senhas |
| Bean Validation | Validações |

### 2.2 Arquitetura

Utilizaremos a **Opção 2**, em que cada Controller será responsável pelas operações e páginas relacionadas à sua entidade.

**HTML + CSS + Thymeleaf**

**Services**

Validações e regras de negócio

**Repositories**

Acesso aos dados

**MariaDB**

### 2.3 Estrutura dos Models

Serão utilizadas somente três entidades.

#### UsuarioEntity

| Atributo | Tipo | Restrição |
|--------|--------|--------|
| id | Long | Chave primária autonumerada |
| nome | String | Obrigatório |
| email | String | Obrigatório e único |
| senha | String | Hash da senha |
| matricula | String | Obrigatório e único |
| reservas | List de ReservaEntity | OneToMany |

#### RecursoEntity

| Atributo | Tipo | Restrição |
|--------|--------|--------|
| id | Long | Chave primária autonumerada |
| descricao | String | Obrigatório |
| tipo | TipoRecurso | Obrigatório |
| reservas | List de ReservaEntity | OneToMany |

O tipo será representado por um Enum:

```java
public enum TipoRecurso {
    ESPACO,
    EQUIPAMENTO
}
```

#### ReservaEntity

| Atributo | Tipo | Restrição |
|--------|--------|--------|
| id | Long | Chave primária autonumerada |
| colaborador | UsuarioEntity | ManyToOne |
| recurso | RecursoEntity | ManyToOne |
| data | LocalDate | Obrigatório |
| horaInicial | LocalTime | Obrigatório |
| horaFinal | LocalTime | Obrigatório |
| dataCancelamento | LocalDateTime | Exigido pelo RF04 |
| observacaoCancelamento | String | Exigido pelo RF04 |

A situação da reserva será identificada pela existência ou ausência da data de cancelamento.

Não criaremos atributos adicionais para status, quantidade de reservas, ranking ou disponibilidade.

### 2.4 Modelo de entidade e relacionamento

PK: chave primária · FK: chave estrangeira · UK: valor único

Os relacionamentos serão bidirecionais, sem exclusão em cascata das reservas, garantindo a preservação do histórico.

### 2.5 Estrutura dos DTOs

Manteremos somente três DTOs, utilizando a mesma classe para cadastro e atualização, quando aplicável.

**UsuarioDto**

---

Long id
        String nome
        String email
        String senha
        String matricula

**RecursoDto**

---

Long id
        String descricao
        TipoRecurso tipo

**ReservaDto**

---

Long id
        Long colaboradorId
        Long recursoId
        LocalDate data
        LocalTime horaInicial
        LocalTime horaFinal

O `UsuarioDto` será reutilizado nas operações de cadastro, atualização e listagem, porém nunca receberá a senha armazenada no banco para exibição.

O `ReservaDto` será utilizado para cadastrar reservas. O cancelamento receberá a observação diretamente pelo Controller utilizando `@RequestParam`.

Não será necessário criar outros DTOs.

### 2.6 Estratégia dos Repositories

**UsuarioRepository**

| Método | Finalidade |
|--------|--------|
| `findByEmailIgnoreCase()` | Buscar usuário pelo e-mail |
| `findByMatricula()` | Verificar matrícula cadastrada |

**RecursoRepository**

| Método | Finalidade |
|--------|--------|
| `listarPorUtilizacao()` | Listagem inteligente dos recursos |

**ReservaRepository**

| Método | Finalidade |
|--------|--------|
| `existsByColaborador_Id()` | Verificar vínculo com usuário |
| `existsByRecurso_Id()` | Verificar vínculo com recurso |
| `buscarAgenda()` | Consultar reservas não canceladas |
| `existeConflito()` | Identificar sobreposição de horários |

Os métodos padrões como `findAll()`, `findById()`, `save()` e `delete()` serão herdados do `JpaRepository`, não sendo necessário declará-los novamente.

### 2.7 Estratégia dos Services

| Service | Métodos planejados |
|--------|--------|
| UsuarioService | `cadastrar()`, `obter()`, `buscarPorId()`, `atualizar()`, `remover()` |
| RecursoService | `cadastrar()`, `obter()`, `buscarPorId()`, `atualizar()`, `remover()` |
| ReservaService | `cadastrar()`, `obter()`, `buscarPorId()`, `cancelar()`, `consultarAgenda()` |

As validações serão realizadas principalmente nos Services. Os Controllers serão responsáveis por receber os dados, chamar os métodos correspondentes e retornar as páginas com mensagens de sucesso ou erro.

### 2.8 Estratégia dos Controllers

#### UsuarioController

| Método HTTP | Endpoint | Função |
|--------|--------|--------|
| GET | `/usuarios` | Listar |
| GET | `/usuarios/novo` | Abrir formulário |
| GET | `/usuarios/editar/{id}` | Abrir edição |
| POST | `/usuarios` | Cadastrar |
| PUT | `/usuarios/{id}` | Atualizar |
| DELETE | `/usuarios/{id}` | Excluir |

#### RecursoController

| Método HTTP | Endpoint | Função |
|--------|--------|--------|
| GET | `/recursos` | Listar por ranking |
| GET | `/recursos/novo` | Abrir formulário |
| GET | `/recursos/editar/{id}` | Abrir edição |
| POST | `/recursos` | Cadastrar |
| PUT | `/recursos/{id}` | Atualizar |
| DELETE | `/recursos/{id}` | Excluir |

#### ReservaController

| Método HTTP | Endpoint | Função |
|--------|--------|--------|
| GET | `/reservas` | Listar |
| GET | `/reservas/nova` | Abrir formulário |
| GET | `/reservas/{id}` | Visualizar |
| POST | `/reservas` | Cadastrar |
| GET | `/reservas/cancelar/{id}` | Abrir confirmação |
| PUT | `/reservas/cancelar/{id}` | Cancelar |
| GET | `/agenda` | Consultar agenda |

#### LoginController e Spring Security

| Método HTTP | Endpoint | Função |
|--------|--------|--------|
| GET | `/login` | Exibir login |
| POST | `/login` | Autenticar |
| POST | `/logout` | Encerrar sessão |

O Spring Security será responsável por processar o login e o logout.

Para permitir os métodos `PUT` e `DELETE` nos formulários HTML, será utilizada a configuração:

```properties
spring.mvc.hiddenmethod.filter.enabled=true
```

Todos os Controllers utilizarão `@Controller`.

---



## Decisões da implementação

- O pacote `com.senai.sa` e a classe `SaApplication` foram preservados do projeto-base. O Maven compila para Java 21.
- O esquema e as cardinalidades são detalhados no [MER](../../../docs/mer.md).
- Gravações de reservas usam isolamento READ COMMITTED e bloqueio pessimista. O cadastro bloqueia o colaborador e depois o recurso. O cancelamento bloqueia o mesmo recurso e lê novamente a reserva antes de alterá-la. As exclusões bloqueiam o registro que seria removido antes de verificar o histórico.
- A matrícula é normalizada para maiúsculas e o e-mail para minúsculas. Ambos têm restrições únicas no banco, que também cobrem gravações simultâneas.
- A sessão usa o ID do usuário como identidade interna. O login continua usando o e-mail. Assim, editar o próprio e-mail não contorna a proteção de exclusão da conta em uso.
- A configuração normal usa MariaDB com validação de esquema. A execução automatizada usa H2 em memória, com propriedades definidas no teste.
