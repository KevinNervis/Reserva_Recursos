package com.senai.sa.entities;

import jakarta.persistence.*;
import com.senai.sa.enums.TipoRecurso;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "recurso")
public class RecursoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoRecurso tipo;

    @OneToMany(mappedBy = "recurso")
    private List<ReservaEntity> reservas = new ArrayList<>();

    public RecursoEntity() {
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

    public List<ReservaEntity> getReservas() {
        return reservas;
    }
}
