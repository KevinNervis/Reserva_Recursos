package com.senai.sa.services;

import com.senai.sa.dtos.ReservaDto;
import com.senai.sa.entities.RecursoEntity;
import com.senai.sa.entities.ReservaEntity;
import com.senai.sa.entities.UsuarioEntity;
import com.senai.sa.repositories.RecursoRepository;
import com.senai.sa.repositories.ReservaRepository;
import com.senai.sa.repositories.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class ReservaService {
    private static final LocalTime ABERTURA = LocalTime.of(8, 0);
    private static final LocalTime FECHAMENTO = LocalTime.of(18, 0);

    private final ReservaRepository reservas;
    private final UsuarioRepository usuarios;
    private final RecursoRepository recursos;

    public ReservaService(ReservaRepository reservas, UsuarioRepository usuarios, RecursoRepository recursos) {
        this.reservas = reservas;
        this.usuarios = usuarios;
        this.recursos = recursos;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Long cadastrar(ReservaDto dto) {
        if (dto.getData() == null || dto.getHoraInicial() == null || dto.getHoraFinal() == null
                || dto.getColaboradorId() == null || dto.getRecursoId() == null) {
            throw new IllegalArgumentException("Preencha todos os campos da reserva.");
        }
        LocalTime inicio = dto.getHoraInicial();
        LocalTime fim = dto.getHoraFinal();
        if (!fim.isAfter(inicio) || inicio.isBefore(ABERTURA) || fim.isAfter(FECHAMENTO)) {
            throw new IllegalArgumentException("Informe um intervalo crescente entre 08h e 18h.");
        }
        if (inicio.getNano() != 0 || fim.getNano() != 0) {
            throw new IllegalArgumentException("Informe horários sem frações de segundo.");
        }

        UsuarioEntity colaborador = usuarios.bloquear(dto.getColaboradorId())
                .orElseThrow(() -> new IllegalArgumentException("Colaborador não encontrado."));
        // A próxima transação só consulta os conflitos depois que esta liberar o recurso.
        RecursoEntity recurso = recursos.bloquear(dto.getRecursoId())
                .orElseThrow(() -> new IllegalArgumentException("Recurso não encontrado."));

        if (!LocalDateTime.of(dto.getData(), inicio).isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("O início da reserva deve estar no futuro.");
        }
        if (reservas.existeConflito(recurso.getId(), dto.getData(), inicio, fim)) {
            throw new IllegalArgumentException("Já existe uma reserva para este recurso nesse intervalo.");
        }

        ReservaEntity reserva = new ReservaEntity();
        reserva.setColaborador(colaborador);
        reserva.setRecurso(recurso);
        reserva.setData(dto.getData());
        reserva.setHoraInicial(inicio);
        reserva.setHoraFinal(fim);
        return reservas.save(reserva).getId();
    }

    public List<ReservaEntity> obter() {
        return reservas.findAllByOrderByDataDescHoraInicialDescIdDesc();
    }

    public ReservaEntity buscarPorId(Long id) {
        return reservas.findWithDetailsById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Reserva não encontrada."));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void cancelar(Long id, String observacao) {
        Long recursoId = reservas.buscarRecursoId(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Reserva não encontrada."));
        recursos.bloquear(recursoId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Recurso não encontrado."));

        ReservaEntity reserva = buscarPorId(id);
        LocalDateTime agora = LocalDateTime.now();
        if (!podeCancelar(reserva, agora)) {
            throw new IllegalArgumentException("Apenas reservas futuras e não canceladas podem ser canceladas.");
        }
        String texto = observacao.strip();
        if (texto.length() > 500) {
            throw new IllegalArgumentException("A observação deve ter até 500 caracteres.");
        }
        reserva.setDataCancelamento(agora);
        reserva.setObservacaoCancelamento(texto.isEmpty() ? null : texto);
    }

    public boolean podeCancelar(ReservaEntity reserva, LocalDateTime agora) {
        return reserva.getDataCancelamento() == null
                && LocalDateTime.of(reserva.getData(), reserva.getHoraInicial()).isAfter(agora);
    }

    public List<ReservaEntity> consultarAgenda(Long recursoId, LocalDate data) {
        if (!recursos.existsById(recursoId)) {
            throw new IllegalArgumentException("Recurso não encontrado.");
        }
        return reservas.buscarAgenda(recursoId, data);
    }
}
