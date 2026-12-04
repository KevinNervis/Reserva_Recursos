# Modelo entidade-relacionamento

```mermaid
erDiagram
    USUARIO ||--o{ RESERVA : colaborador
    RECURSO ||--o{ RESERVA : recurso

    USUARIO {
        bigint id PK
        varchar_120 nome
        varchar_180 email UK
        varchar_60 senha
        varchar_40 matricula UK
    }

    RECURSO {
        bigint id PK
        varchar_20 tipo
        varchar_160 descricao
    }

    RESERVA {
        bigint id PK
        bigint colaborador_id FK
        bigint recurso_id FK
        date data
        time hora_inicial
        time hora_final
        datetime data_cancelamento
        varchar_500 observacao_cancelamento
    }
```

| Tabela | Chaves e restrições |
| --- | --- |
| `usuario` | `id` autoincrementável. Nome, e-mail, senha BCrypt e matrícula obrigatórios. E-mail e matrícula únicos. |
| `recurso` | `id` autoincrementável. Descrição e tipo obrigatórios. Tipos `ESPACO` e `EQUIPAMENTO`. |
| `reserva` | `id` autoincrementável. `colaborador_id` referencia `usuario.id` e `recurso_id` referencia `recurso.id`. As duas referências, a data e os horários são obrigatórios. Data e observação de cancelamento aceitam nulo. |

Cada reserva pertence a exatamente um colaborador e um recurso. Cada colaborador e recurso pode ter zero ou mais reservas. As chaves estrangeiras preservam o histórico sem exclusão em cascata. A agenda usa o índice `idx_reserva_agenda` em `(recurso_id, data, hora_inicial)`. A data de cancelamento preenchida identifica uma reserva cancelada.

