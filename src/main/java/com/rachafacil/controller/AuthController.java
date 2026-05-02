package com.rachafacil.controller;

import com.rachafacil.dto.request.LoginRequest;
import com.rachafacil.dto.request.RegisterProprietarioRequest;
import com.rachafacil.dto.request.RegisterUsuarioRequest;
import com.rachafacil.dto.response.AuthResponse;
import com.rachafacil.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/usuario/cadastro")
    public ResponseEntity<AuthResponse> cadastrarUsuario(
            @Valid @RequestBody RegisterUsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.registrarUsuario(request));
    }

    @PostMapping("/proprietario/cadastro")
    public ResponseEntity<AuthResponse> cadastrarProprietario(
            @Valid @RequestBody RegisterProprietarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.registrarProprietario(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/proprietario/login")
    public ResponseEntity<AuthResponse> loginProprietario(
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.loginProprietario(request));
    }
}