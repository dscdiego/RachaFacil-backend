package com.rachafacil.controller;

import com.rachafacil.dto.request.ReservaRequest;
import com.rachafacil.dto.response.ReservaResponse;
import com.rachafacil.entity.Usuario;
import com.rachafacil.repository.UsuarioRepository;
import com.rachafacil.service.ReservaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservas")
@RequiredArgsConstructor
public class ReservaController {

    private final ReservaService reservaService;
    private final UsuarioRepository usuarioRepository;

    @PostMapping
    public ResponseEntity<ReservaResponse> criar(
            @Valid @RequestBody ReservaRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long usuarioId = getUsuarioId(userDetails);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservaService.criar(request, usuarioId));
    }

    @GetMapping
    public ResponseEntity<List<ReservaResponse>> minhasReservas(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long usuarioId = getUsuarioId(userDetails);
        return ResponseEntity.ok(reservaService.listarPorUsuario(usuarioId));
    }

    @PatchMapping("/{id}/confirmar")
    public ResponseEntity<ReservaResponse> confirmar(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long usuarioId = getUsuarioId(userDetails);
        return ResponseEntity.ok(reservaService.confirmarPagamento(id, usuarioId));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<ReservaResponse> cancelar(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long usuarioId = getUsuarioId(userDetails);
        return ResponseEntity.ok(reservaService.cancelar(id, usuarioId));
    }

    @GetMapping("/proprietario")
    public ResponseEntity<List<ReservaResponse>> reservasProprietario(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long proprietarioId = getUsuarioId(userDetails);
        return ResponseEntity.ok(reservaService.listarPorProprietario(proprietarioId));
    }

    private Long getUsuarioId(UserDetails userDetails) {
        Usuario usuario = usuarioRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));
        return usuario.getId();
    }
}
