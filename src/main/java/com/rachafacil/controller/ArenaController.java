package com.rachafacil.controller;

import com.rachafacil.dto.request.ArenaRequest;
import com.rachafacil.dto.request.HorarioRequest;
import com.rachafacil.dto.response.ArenaResponse;
import com.rachafacil.dto.response.HorarioResponse;
import com.rachafacil.entity.StatusHorario;
import com.rachafacil.entity.Usuario;
import com.rachafacil.repository.UsuarioRepository;
import com.rachafacil.service.ArenaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ArenaController {

    private final ArenaService arenaService;
    private final UsuarioRepository usuarioRepository;

    // ── Rotas públicas ──────────────────────────────────────────────────────

    @GetMapping("/api/arenas")
    public ResponseEntity<List<ArenaResponse>> listar(
            @RequestParam(required = false) String busca) {
        if (busca != null && !busca.isBlank()) {
            return ResponseEntity.ok(arenaService.buscar(busca));
        }
        return ResponseEntity.ok(arenaService.listarAtivas());
    }

    @GetMapping("/api/arenas/{id}")
    public ResponseEntity<ArenaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(arenaService.buscarPorId(id));
    }

    // ── Rotas do proprietário ───────────────────────────────────────────────

    @GetMapping("/api/proprietario/arenas")
    public ResponseEntity<List<ArenaResponse>> minhasArenas(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long proprietarioId = getUsuarioId(userDetails);
        return ResponseEntity.ok(arenaService.listarPorProprietario(proprietarioId));
    }

    @PostMapping("/api/proprietario/arenas")
    public ResponseEntity<ArenaResponse> cadastrar(
            @Valid @RequestBody ArenaRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long proprietarioId = getUsuarioId(userDetails);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(arenaService.cadastrar(request, proprietarioId));
    }

    @PutMapping("/api/proprietario/arenas/{id}")
    public ResponseEntity<ArenaResponse> editar(
            @PathVariable Long id,
            @Valid @RequestBody ArenaRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long proprietarioId = getUsuarioId(userDetails);
        return ResponseEntity.ok(arenaService.editar(id, request, proprietarioId));
    }

    @DeleteMapping("/api/proprietario/arenas/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long proprietarioId = getUsuarioId(userDetails);
        arenaService.excluir(id, proprietarioId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/proprietario/arenas/{arenaId}/horarios")
    public ResponseEntity<HorarioResponse> adicionarHorario(
            @PathVariable Long arenaId,
            @Valid @RequestBody HorarioRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long proprietarioId = getUsuarioId(userDetails);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(arenaService.adicionarHorario(arenaId, request, proprietarioId));
    }

    @PatchMapping("/api/proprietario/horarios/{horarioId}/status")
    public ResponseEntity<HorarioResponse> alterarStatusHorario(
            @PathVariable Long horarioId,
            @RequestParam StatusHorario status,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long proprietarioId = getUsuarioId(userDetails);
        return ResponseEntity.ok(arenaService.alterarStatusHorario(horarioId, status, proprietarioId));
    }

    // ── Helper ──────────────────────────────────────────────────────────────

    private Long getUsuarioId(UserDetails userDetails) {
        String email = userDetails.getUsername().split("\\|")[0];
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));
        return usuario.getId();
    }
}