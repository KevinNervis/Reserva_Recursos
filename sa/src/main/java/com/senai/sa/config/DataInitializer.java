package com.senai.sa.config;

import com.senai.sa.dtos.UsuarioDto;
import com.senai.sa.repositories.UsuarioRepository;
import com.senai.sa.services.UsuarioService;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements ApplicationRunner {
    private final UsuarioRepository usuarios;
    private final UsuarioService service;
    private final Validator validator;
    private final String email;
    private final String senha;

    public DataInitializer(UsuarioRepository usuarios, UsuarioService service, Validator validator,
                           @Value("${reservas.inicial.email:${APP_INITIAL_EMAIL:teste@reservas.local}}") String email,
                           @Value("${reservas.inicial.senha:${APP_INITIAL_PASSWORD:}}") String senha) {
        this.usuarios = usuarios;
        this.service = service;
        this.validator = validator;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (senha.isBlank() || usuarios.count() > 0) {
            return;
        }
        UsuarioDto inicial = new UsuarioDto();
        inicial.setNome("Usuário de teste");
        inicial.setEmail(email);
        inicial.setMatricula("TESTE-001");
        inicial.setSenha(senha);
        if (!validator.validate(inicial).isEmpty()) {
            throw new IllegalArgumentException("Verifique o e-mail do usuário inicial.");
        }
        service.cadastrar(inicial);
    }
}
