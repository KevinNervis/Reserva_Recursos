package com.senai.sa.repositories;

import com.senai.sa.entities.ReservaEntity;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ReservaRepository extends JpaRepository<ReservaEntity, Long> {
    boolean existsByColaborador_Id(Long id);
    boolean existsByRecurso_Id(Long id);

    @EntityGraph(attributePaths = {"colaborador", "recurso"})
    List<ReservaEntity> findAllByOrderByDataDescHoraInicialDescIdDesc();

    @EntityGraph(attributePaths = {"colaborador", "recurso"})
    Optional<ReservaEntity> findWithDetailsById(Long id);

    @Query("select a.recurso.id from ReservaEntity a where a.id = :id")
    Optional<Long> buscarRecursoId(@Param("id") Long id);

    @Query("""
            select a from ReservaEntity a join fetch a.colaborador
            where a.recurso.id = :recursoId and a.data = :data
              and a.dataCancelamento is null
            order by a.horaInicial, a.id
            """)
    List<ReservaEntity> buscarAgenda(@Param("recursoId") Long recursoId, @Param("data") LocalDate data);

    @Query("""
            select count(a) > 0 from ReservaEntity a
            where a.recurso.id = :recursoId and a.data = :data
              and a.dataCancelamento is null
              and a.horaInicial < :fim and a.horaFinal > :inicio
            """)
    boolean existeConflito(@Param("recursoId") Long recursoId, @Param("data") LocalDate data,
                           @Param("inicio") LocalTime inicio, @Param("fim") LocalTime fim);
}
