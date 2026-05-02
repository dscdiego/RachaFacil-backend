package com.rachafacil.service;

import com.rachafacil.dto.request.ReservaRequest;
import com.rachafacil.dto.response.ReservaResponse;
import com.rachafacil.entity.*;
import com.rachafacil.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final ArenaRepository arenaRepository;
    private final HorarioArenaRepository horarioRepository;
    private final UsuarioRepository usuarioRepository;

    // Cupons válidos — futuramente virão do banco
    private static final Map<String, Double> CUPONS = Map.of(
            "RACHA10", 0.10,
            "ARENA20", 0.20
    );

    @Transactional
    public ReservaResponse criar(ReservaRequest request, Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));

        Arena arena = arenaRepository.findById(request.getArenaId())
                .orElseThrow(() -> new IllegalArgumentException("Arena não encontrada"));

        if (arena.getStatus() != StatusArena.ATIVA) {
            throw new IllegalStateException("Arena não está disponível para reservas");
        }

        HorarioArena horario = horarioRepository.findById(request.getHorarioId())
                .orElseThrow(() -> new IllegalArgumentException("Horário não encontrado"));

        if (horario.getStatus() != StatusHorario.DISPONIVEL) {
            throw new IllegalStateException("Horário não está disponível");
        }

        // Verifica se já existe reserva confirmada neste horário e data
        boolean horarioOcupado = !reservaRepository
                .findByArenaIdAndDataAndStatus(arena.getId(), request.getData(), StatusReserva.CONFIRMADA)
                .stream()
                .filter(r -> r.getHorario().getId().equals(horario.getId()))
                .toList()
                .isEmpty();

        if (horarioOcupado) {
            throw new IllegalStateException("Horário já reservado para esta data");
        }

        double valorBase = horario.getPreco();
        double desconto = 0.0;

        if (request.getCupom() != null && !request.getCupom().isBlank()) {
            Double percentual = CUPONS.get(request.getCupom().toUpperCase().trim());
            if (percentual != null) {
                desconto = valorBase * percentual;
            }
        }

        Reserva reserva = Reserva.builder()
                .usuario(usuario)
                .arena(arena)
                .horario(horario)
                .data(request.getData())
                .valor(valorBase)
                .desconto(desconto)
                .formaPagamento(request.getFormaPagamento())
                .cupom(request.getCupom())
                .build();

        reservaRepository.save(reserva);

        return toResponse(reserva);
    }

    @Transactional
    public ReservaResponse confirmarPagamento(Long reservaId, Long usuarioId) {
        Reserva reserva = buscarReservaDoUsuario(reservaId, usuarioId);

        if (reserva.getStatus() != StatusReserva.PENDENTE) {
            throw new IllegalStateException("Reserva não está pendente");
        }

        reserva.setStatus(StatusReserva.CONFIRMADA);
        reserva.getHorario().setStatus(StatusHorario.OCUPADO);

        return toResponse(reservaRepository.save(reserva));
    }

    @Transactional
    public ReservaResponse cancelar(Long reservaId, Long usuarioId) {
        Reserva reserva = buscarReservaDoUsuario(reservaId, usuarioId);

        if (reserva.getStatus() == StatusReserva.CANCELADA) {
            throw new IllegalStateException("Reserva já está cancelada");
        }

        reserva.setStatus(StatusReserva.CANCELADA);

        if (reserva.getHorario().getStatus() == StatusHorario.OCUPADO) {
            reserva.getHorario().setStatus(StatusHorario.DISPONIVEL);
        }

        return toResponse(reservaRepository.save(reserva));
    }

    public List<ReservaResponse> listarPorUsuario(Long usuarioId) {
        return reservaRepository.findByUsuarioId(usuarioId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<ReservaResponse> listarPorProprietario(Long proprietarioId) {
        return reservaRepository.findByArenaProprietarioId(proprietarioId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private Reserva buscarReservaDoUsuario(Long reservaId, Long usuarioId) {
        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new IllegalArgumentException("Reserva não encontrada"));

        if (!reserva.getUsuario().getId().equals(usuarioId)) {
            throw new SecurityException("Sem permissão para acessar esta reserva");
        }

        return reserva;
    }

    public ReservaResponse toResponse(Reserva r) {
        return ReservaResponse.builder()
                .id(r.getId())
                .nomeArena(r.getArena().getNome())
                .localidadeArena(r.getArena().getLocalidade())
                .horario(r.getHorario().getHora())
                .data(r.getData())
                .valor(r.getValor())
                .desconto(r.getDesconto())
                .valorFinal(r.getValor() - r.getDesconto())
                .status(r.getStatus())
                .formaPagamento(r.getFormaPagamento())
                .cupom(r.getCupom())
                .criadoEm(r.getCriadoEm())
                .build();
    }
}
