package com.rachafacil.repository;

import com.rachafacil.entity.HorarioArena;
import com.rachafacil.entity.StatusHorario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HorarioArenaRepository extends JpaRepository<HorarioArena, Long> {
    List<HorarioArena> findByArenaId(Long arenaId);
    List<HorarioArena> findByArenaIdAndStatus(Long arenaId, StatusHorario status);
}
