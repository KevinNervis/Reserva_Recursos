package com.senai.sa.services;

import com.senai.sa.dtos.UsuarioDto;
import com.senai.sa.entities.UsuarioEntity;
import com.senai.sa.repositories.ReservaRepository;
import com.senai.sa.repositories.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final ReservaRepository reservas;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, ReservaRepository reservas, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.reservas = reservas;
        this.encoder = encoder;
    }

    public List<UsuarioDto> obter() {
        return usuarios.findAllByOrderByNomeAsc().stream().map(this::paraDto).toList();
    }

    public UsuarioDto buscarPorId(Long id) {
        return usuarios.findById(id).map(this::paraDto)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Usuário não encontrado."));
    }

    @Transactional
    public void cadastrar(UsuarioDto dto) {
        UsuarioEntity usuario = new UsuarioEntity();
        preencher(usuario, dto);
        usuarios.saveAndFlush(usuario);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void atualizar(Long id, UsuarioDto dto) {
        UsuarioEntity usuario = bloquear(id);
        preencher(usuario, dto);
        usuarios.saveAndFlush(usuario);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void remover(Long id, Long usuarioDaSessao) {
        UsuarioEntity usuario = bloquear(id);
        if (id.equals(usuarioDaSessao)) {
            throw new IllegalArgumentException("Você não pode excluir sua própria conta.");
        }
        if (reservas.existsByColaborador_Id(id)) {
            throw new IllegalArgumentException("O usuário possui histórico de reservas.");
        }
        usuarios.delete(usuario);
        usuarios.flush();
    }

    private UsuarioEntity bloquear(Long id) {
        return usuarios.bloquear(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Usuário não encontrado."));
    }

    private void preencher(UsuarioEntity usuario, UsuarioDto dto) {
        String email = dto.getEmail().strip().toLowerCase(Locale.ROOT);
        String matricula = dto.getMatricula().strip().toUpperCase(Locale.ROOT);
        if (matricula.length() > 40) {
            throw new IllegalArgumentException("A matrícula deve ter até 40 caracteres.");
        }

        if (usuarios.findByEmailIgnoreCase(email).filter(u -> !u.getId().equals(usuario.getId())).isPresent()) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }
        if (usuarios.findByMatricula(matricula).filter(u -> !u.getId().equals(usuario.getId())).isPresent()) {
            throw new IllegalArgumentException("Matrícula já cadastrada.");
        }

        String senha = dto.getSenha();
        if (usuario.getId() == null || (senha != null && !senha.isEmpty())) {
            if (senha == null || senha.isBlank() || senha.codePointCount(0, senha.length()) < 5
                    || senha.getBytes(StandardCharsets.UTF_8).length > 72) {
                throw new IllegalArgumentException("A senha deve ter ao menos 5 caracteres e até 72 bytes.");
            }
            usuario.setSenha(encoder.encode(senha));
        }
        usuario.setNome(dto.getNome().strip());
        usuario.setEmail(email);
        usuario.setMatricula(matricula);
    }

    private UsuarioDto paraDto(UsuarioEntity usuario) {
        UsuarioDto dto = new UsuarioDto();
        dto.setId(usuario.getId());
        dto.setNome(usuario.getNome());
        dto.setEmail(usuario.getEmail());
        dto.setMatricula(usuario.getMatricula());
        return dto;
    }
}
