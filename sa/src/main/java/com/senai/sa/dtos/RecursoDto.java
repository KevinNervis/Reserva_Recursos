package com.senai.sa.dtos;

import jakarta.validation.constraints.*;
import com.senai.sa.enums.TipoRecurso;

public class RecursoDto {
    private Long id;

    @NotBlank(message = "Informe a descrição.")
    @Size(max = 160)
    private String descricao;

    @NotNull(message = "Selecione o tipo.")
    private TipoRecurso tipo;

    public RecursoDto() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public TipoRecurso getTipo() {
        return tipo;
    }

    public void setTipo(TipoRecurso tipo) {
        this.tipo = tipo;
    }
}
