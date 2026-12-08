package com.senai.sa.repositories;

import com.senai.sa.entities.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.List;

public interface RecursoRepository extends JpaRepository<RecursoEntity, Long> {
    @Query("""
            select r as recurso, count(reserva.id) as totalReservas from RecursoEntity r
            left join r.reservas reserva on reserva.dataCancelamento is null
            group by r.id, r.descricao, r.tipo
            order by count(reserva.id) desc, lower(r.descricao) asc, r.id asc
            """)
    List<Utilizacao> listarPorUtilizacao();

    interface Utilizacao {
        RecursoEntity getRecurso();
        long getTotalReservas();
    }

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from RecursoEntity r where r.id = :id")
    Optional<RecursoEntity> bloquear(@Param("id") Long id);
}
