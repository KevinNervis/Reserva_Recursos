package com.senai.sa.services;

import com.senai.sa.dtos.RecursoDto;
import com.senai.sa.entities.RecursoEntity;
import com.senai.sa.repositories.RecursoRepository;
import com.senai.sa.repositories.ReservaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class RecursoService {
    private final RecursoRepository recursos;
    private final ReservaRepository reservas;

    public RecursoService(RecursoRepository recursos, ReservaRepository reservas) {
        this.recursos = recursos;
        this.reservas = reservas;
    }

    public List<RecursoDto> obter() {
        return recursos.listarPorUtilizacao().stream()
                .map(item -> paraDto(item.getRecurso())).toList();
    }

    public List<RecursoDto> obterEmOrdemAlfabetica() {
        return recursos.findAll().stream().map(this::paraDto).sorted(ordemAlfabetica()).toList();
    }

    public SelecaoRecursos obterParaSelecao() {
        var porUtilizacao = recursos.listarPorUtilizacao();
        int tamanhoRanking = (int) porUtilizacao.stream()
                .takeWhile(item -> item.getTotalReservas() > 0)
                .limit(10)
                .count();
        var ordem = ordemAlfabetica();
        var maisUsados = porUtilizacao.subList(0, tamanhoRanking).stream()
                .map(item -> paraDto(item.getRecurso())).sorted(ordem).toList();
        var demais = porUtilizacao.subList(tamanhoRanking, porUtilizacao.size()).stream()
                .map(item -> paraDto(item.getRecurso())).sorted(ordem).toList();
        return new SelecaoRecursos(maisUsados, demais);
    }

    public record SelecaoRecursos(List<RecursoDto> maisUsados, List<RecursoDto> demais) {}

    private Comparator<RecursoDto> ordemAlfabetica() {
        Collator collator = Collator.getInstance(Locale.forLanguageTag("pt-BR"));
        collator.setStrength(Collator.SECONDARY);
        return Comparator.comparing(RecursoDto::getDescricao, collator).thenComparing(RecursoDto::getId);
    }

    public RecursoDto buscarPorId(Long id) {
        return recursos.findById(id).map(this::paraDto)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Recurso não encontrado."));
    }

    public void cadastrar(RecursoDto dto) {
        RecursoEntity recurso = new RecursoEntity();
        preencher(recurso, dto);
        recursos.save(recurso);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void atualizar(Long id, RecursoDto dto) {
        preencher(bloquear(id), dto);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void remover(Long id) {
        RecursoEntity recurso = bloquear(id);
        if (reservas.existsByRecurso_Id(id)) {
            throw new IllegalArgumentException("O recurso possui histórico de reservas.");
        }
        recursos.delete(recurso);
        recursos.flush();
    }

    private RecursoEntity bloquear(Long id) {
        return recursos.bloquear(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Recurso não encontrado."));
    }

    private void preencher(RecursoEntity recurso, RecursoDto dto) {
        recurso.setDescricao(dto.getDescricao().strip());
        recurso.setTipo(dto.getTipo());
    }

    private RecursoDto paraDto(RecursoEntity recurso) {
        RecursoDto dto = new RecursoDto();
        dto.setId(recurso.getId());
        dto.setDescricao(recurso.getDescricao());
        dto.setTipo(recurso.getTipo());
        return dto;
    }
}
