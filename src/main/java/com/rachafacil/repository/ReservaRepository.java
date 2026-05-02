package com.rachafacil.repository;

import com.rachafacil.entity.Reserva;
import com.rachafacil.entity.StatusReserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByUsuarioId(Long usuarioId);

    List<Reserva> findByArenaId(Long arenaId);

    List<Reserva> findByArenaProprietarioId(Long proprietarioId);

    List<Reserva> findByArenaIdAndDataAndStatus(Long arenaId, LocalDate data, StatusReserva status);

    @Query("SELECT COUNT(r) FROM Reserva r WHERE r.arena.proprietario.id = :proprietarioId AND r.data = :data")
    Long contarReservasDia(@Param("proprietarioId") Long proprietarioId, @Param("data") LocalDate data);

    @Query("SELECT COALESCE(SUM(r.valor - r.desconto), 0) FROM Reserva r " +
           "WHERE r.arena.proprietario.id = :proprietarioId " +
           "AND MONTH(r.data) = :mes AND YEAR(r.data) = :ano " +
           "AND r.status = 'CONFIRMADA'")
    Double faturamentoMes(@Param("proprietarioId") Long proprietarioId,
                          @Param("mes") int mes,
                          @Param("ano") int ano);
}
