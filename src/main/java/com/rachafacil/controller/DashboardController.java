package com.rachafacil.controller;

import com.rachafacil.dto.response.DashboardResponse;
import com.rachafacil.dto.response.ReservaResponse;
import com.rachafacil.entity.*;
import com.rachafacil.repository.*;
import com.rachafacil.service.ReservaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/proprietario/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final UsuarioRepository usuarioRepository;
    private final ArenaRepository arenaRepository;
    private final ReservaRepository reservaRepository;
    private final HorarioArenaRepository horarioRepository;
    private final ReservaService reservaService;

    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboard(
            @AuthenticationPrincipal UserDetails userDetails) {

        String email = userDetails.getUsername().split("\\|")[0];
        Usuario proprietario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Proprietário não encontrado"));

        Long proprietarioId = proprietario.getId();
        LocalDate hoje = LocalDate.now();
        int mes = hoje.getMonthValue();
        int ano = hoje.getYear();

        // Reservas de hoje
        Long reservasHoje = reservaRepository.contarReservasDia(proprietarioId, hoje);

        // Faturamento do dia
        Double faturamentoDia = reservaRepository
                .findByArenaProprietarioId(proprietarioId).stream()
                .filter(r -> r.getData().equals(hoje) && r.getStatus() == StatusReserva.CONFIRMADA)
                .mapToDouble(r -> r.getValor() - r.getDesconto())
                .sum();

        // Arenas ativas
        Long arenasAtivas = arenaRepository.findByProprietarioId(proprietarioId).stream()
                .filter(a -> a.getStatus() == StatusArena.ATIVA)
                .count();

        // Horários disponíveis
        Long horariosDisponiveis = arenaRepository.findByProprietarioId(proprietarioId).stream()
                .flatMap(a -> horarioRepository.findByArenaId(a.getId()).stream())
                .filter(h -> h.getStatus() == StatusHorario.DISPONIVEL)
                .count();

        // Faturamento do mês
        Double faturamentoMes = reservaRepository.faturamentoMes(proprietarioId, mes, ano);
        if (faturamentoMes == null) faturamentoMes = 0.0;

        // Reservas confirmadas no mês
        Long reservasConfirmadasMes = reservaRepository.findByArenaProprietarioId(proprietarioId).stream()
                .filter(r -> r.getData().getMonthValue() == mes
                        && r.getData().getYear() == ano
                        && r.getStatus() == StatusReserva.CONFIRMADA)
                .count();

        // Pendências (reservas pendentes)
        Double pendencias = reservaRepository.findByArenaProprietarioId(proprietarioId).stream()
                .filter(r -> r.getStatus() == StatusReserva.PENDENTE)
                .mapToDouble(r -> r.getValor() - r.getDesconto())
                .sum();

        // Últimas 5 reservas
        List<ReservaResponse> ultimasReservas = reservaRepository
                .findByArenaProprietarioId(proprietarioId).stream()
                .sorted((a, b) -> b.getCriadoEm().compareTo(a.getCriadoEm()))
                .limit(5)
                .map(reservaService::toResponse)
                .collect(Collectors.toList());

        DashboardResponse response = DashboardResponse.builder()
                .reservasHoje(reservasHoje)
                .faturamentoDia(faturamentoDia)
                .arenasAtivas(arenasAtivas)
                .horariosDisponiveis(horariosDisponiveis)
                .faturamentoMes(faturamentoMes)
                .reservasConfirmadasMes(reservasConfirmadasMes)
                .pendencias(pendencias)
                .ultimasReservas(ultimasReservas)
                .build();

        return ResponseEntity.ok(response);
    }
}