package com.senai.sa.dtos;

import jakarta.validation.constraints.*;

public class UsuarioDto {
    private Long id;

    @NotBlank(message = "Informe o nome.")
    @Size(max = 120)
    private String nome;

    @NotBlank(message = "Informe o e-mail.")
    @Email(message = "Informe um e-mail válido.")
    @Size(max = 180)
    private String email;

    private String senha;

    @NotBlank(message = "Informe a matrícula.")
    @Size(max = 40)
    private String matricula;

    public UsuarioDto() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }
}
