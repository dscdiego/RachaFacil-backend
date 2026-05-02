package com.rachafacil.repository;

import com.rachafacil.entity.Arena;
import com.rachafacil.entity.StatusArena;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ArenaRepository extends JpaRepository<Arena, Long> {

    List<Arena> findByProprietarioId(Long proprietarioId);

    List<Arena> findByStatus(StatusArena status);

    @Query("SELECT a FROM Arena a WHERE " +
           "LOWER(a.nome) LIKE LOWER(CONCAT('%', :termo, '%')) OR " +
           "LOWER(a.localidade) LIKE LOWER(CONCAT('%', :termo, '%'))")
    List<Arena> buscarPorTermo(@Param("termo") String termo);

    @Query("SELECT a FROM Arena a JOIN a.esportes e WHERE LOWER(e) LIKE LOWER(CONCAT('%', :esporte, '%'))")
    List<Arena> buscarPorEsporte(@Param("esporte") String esporte);
}
