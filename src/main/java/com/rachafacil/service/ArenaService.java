package com.rachafacil.service;

import com.rachafacil.dto.request.ArenaRequest;
import com.rachafacil.dto.request.HorarioRequest;
import com.rachafacil.dto.response.ArenaResponse;
import com.rachafacil.dto.response.HorarioResponse;
import com.rachafacil.entity.*;
import com.rachafacil.repository.ArenaRepository;
import com.rachafacil.repository.HorarioArenaRepository;
import com.rachafacil.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArenaService {

    private final ArenaRepository arenaRepository;
    private final HorarioArenaRepository horarioRepository;
    private final UsuarioRepository usuarioRepository;

    // Listar todas as arenas ativas — destaques primeiro, depois por rating decrescente
    public List<ArenaResponse> listarAtivas() {
        return arenaRepository.findByStatus(StatusArena.ATIVA)
                .stream()
                .sorted((a, b) -> {
                    boolean destaqueA = Boolean.TRUE.equals(a.getDestaque());
                    boolean destaqueB = Boolean.TRUE.equals(b.getDestaque());
                    if (destaqueB != destaqueA) return Boolean.compare(destaqueB, destaqueA);
                    double ratingA = a.getRating() != null ? a.getRating() : 0.0;
                    double ratingB = b.getRating() != null ? b.getRating() : 0.0;
                    return Double.compare(ratingB, ratingA);
                })
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // Buscar por termo — também ordena destaques primeiro
    public List<ArenaResponse> buscar(String termo) {
        return arenaRepository.buscarPorTermo(termo)
                .stream()
                .sorted((a, b) -> {
                    boolean destaqueA = Boolean.TRUE.equals(a.getDestaque());
                    boolean destaqueB = Boolean.TRUE.equals(b.getDestaque());
                    if (destaqueB != destaqueA) return Boolean.compare(destaqueB, destaqueA);
                    double ratingA = a.getRating() != null ? a.getRating() : 0.0;
                    double ratingB = b.getRating() != null ? b.getRating() : 0.0;
                    return Double.compare(ratingB, ratingA);
                })
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // Buscar por ID
    public ArenaResponse buscarPorId(Long id) {
        Arena arena = arenaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Arena não encontrada"));
        return toResponse(arena);
    }

    // Listar arenas do proprietário
    public List<ArenaResponse> listarPorProprietario(Long proprietarioId) {
        return arenaRepository.findByProprietarioId(proprietarioId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // Cadastrar arena — já fica ATIVA e visível imediatamente
    @Transactional
    public ArenaResponse cadastrar(ArenaRequest request, Long proprietarioId) {
        Usuario proprietario = usuarioRepository.findById(proprietarioId)
                .orElseThrow(() -> new IllegalArgumentException("Proprietário não encontrado"));

        Arena arena = Arena.builder()
                .nome(request.getNome())
                .localidade(request.getLocalidade())
                .logradouro(request.getLogradouro())
                .promocao(request.getPromocao())
                .precoBase(request.getPrecoBase())
                .esportes(request.getEsportes())
                .fotos(request.getFotos())
                .status(StatusArena.ATIVA)
                .proprietario(proprietario)
                .build();

        return toResponse(arenaRepository.save(arena));
    }

    // Editar arena
    @Transactional
    public ArenaResponse editar(Long arenaId, ArenaRequest request, Long proprietarioId) {
        Arena arena = arenaRepository.findById(arenaId)
                .orElseThrow(() -> new IllegalArgumentException("Arena não encontrada"));

        if (!arena.getProprietario().getId().equals(proprietarioId)) {
            throw new SecurityException("Sem permissão para editar esta arena");
        }

        arena.setNome(request.getNome());
        arena.setLocalidade(request.getLocalidade());
        arena.setLogradouro(request.getLogradouro());
        arena.setPromocao(request.getPromocao());
        arena.setPrecoBase(request.getPrecoBase());
        arena.setEsportes(request.getEsportes());
        if (request.getFotos() != null) arena.setFotos(request.getFotos());

        return toResponse(arenaRepository.save(arena));
    }

    // Excluir arena
    @Transactional
    public void excluir(Long arenaId, Long proprietarioId) {
        Arena arena = arenaRepository.findById(arenaId)
                .orElseThrow(() -> new IllegalArgumentException("Arena não encontrada"));

        if (!arena.getProprietario().getId().equals(proprietarioId)) {
            throw new SecurityException("Sem permissão para excluir esta arena");
        }

        arenaRepository.delete(arena);
    }

    // Ativar destaque (plano premium)
    @Transactional
    public ArenaResponse ativarDestaque(Long arenaId, Long proprietarioId) {
        Arena arena = arenaRepository.findById(arenaId)
                .orElseThrow(() -> new IllegalArgumentException("Arena não encontrada"));

        if (!arena.getProprietario().getId().equals(proprietarioId)) {
            throw new SecurityException("Sem permissão");
        }

        arena.setDestaque(true);
        return toResponse(arenaRepository.save(arena));
    }

    // Desativar destaque
    @Transactional
    public ArenaResponse desativarDestaque(Long arenaId) {
        Arena arena = arenaRepository.findById(arenaId)
                .orElseThrow(() -> new IllegalArgumentException("Arena não encontrada"));
        arena.setDestaque(false);
        return toResponse(arenaRepository.save(arena));
    }

    // Adicionar horário
    @Transactional
    public HorarioResponse adicionarHorario(Long arenaId, HorarioRequest request, Long proprietarioId) {
        Arena arena = arenaRepository.findById(arenaId)
                .orElseThrow(() -> new IllegalArgumentException("Arena não encontrada"));

        if (!arena.getProprietario().getId().equals(proprietarioId)) {
            throw new SecurityException("Sem permissão");
        }

        HorarioArena horario = HorarioArena.builder()
                .hora(request.getHora())
                .preco(request.getPreco())
                .dias(request.getDias())
                .arena(arena)
                .build();

        return toHorarioResponse(horarioRepository.save(horario));
    }

    // Bloquear/desbloquear horário
    @Transactional
    public HorarioResponse alterarStatusHorario(Long horarioId, StatusHorario novoStatus, Long proprietarioId) {
        HorarioArena horario = horarioRepository.findById(horarioId)
                .orElseThrow(() -> new IllegalArgumentException("Horário não encontrado"));

        if (!horario.getArena().getProprietario().getId().equals(proprietarioId)) {
            throw new SecurityException("Sem permissão");
        }

        horario.setStatus(novoStatus);
        return toHorarioResponse(horarioRepository.save(horario));
    }

    // Mappers
    public ArenaResponse toResponse(Arena arena) {
        return ArenaResponse.builder()
                .id(arena.getId())
                .nome(arena.getNome())
                .localidade(arena.getLocalidade())
                .logradouro(arena.getLogradouro())
                .promocao(arena.getPromocao())
                .precoBase(arena.getPrecoBase())
                .rating(arena.getRating())
                .totalAvaliacoes(arena.getTotalAvaliacoes())
                .status(arena.getStatus())
                .destaque(arena.getDestaque())
                .esportes(arena.getEsportes())
                .fotos(arena.getFotos())
                .proprietarioId(arena.getProprietario().getId())
                .nomeProprietario(arena.getProprietario().getNome())
                .horarios(arena.getHorarios() != null
                        ? arena.getHorarios().stream().map(this::toHorarioResponse).collect(Collectors.toList())
                        : List.of())
                .build();
    }

    public HorarioResponse toHorarioResponse(HorarioArena h) {
        return HorarioResponse.builder()
                .id(h.getId())
                .hora(h.getHora())
                .preco(h.getPreco())
                .status(h.getStatus())
                .dias(h.getDias())
                .build();
    }
}