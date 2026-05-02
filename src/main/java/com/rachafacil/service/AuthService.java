package com.rachafacil.service;

import com.rachafacil.dto.request.LoginRequest;
import com.rachafacil.dto.request.RegisterProprietarioRequest;
import com.rachafacil.dto.request.RegisterUsuarioRequest;
import com.rachafacil.dto.response.AuthResponse;
import com.rachafacil.entity.TipoUsuario;
import com.rachafacil.entity.Usuario;
import com.rachafacil.repository.UsuarioRepository;
import com.rachafacil.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    public AuthResponse registrarUsuario(RegisterUsuarioRequest request) {
        if (usuarioRepository.existsByEmailAndTipo(
                request.getEmail().toLowerCase(), TipoUsuario.USUARIO)) {
            throw new IllegalArgumentException("E-mail já cadastrado como usuário");
        }

        Usuario usuario = Usuario.builder()
                .nome(request.getNome().trim())
                .email(request.getEmail().toLowerCase().trim())
                .senha(passwordEncoder.encode(request.getSenha()))
                .telefone(request.getTelefone())
                .tipo(TipoUsuario.USUARIO)
                .build();

        usuarioRepository.save(usuario);
        return gerarAuthResponse(usuario);
    }

    public AuthResponse registrarProprietario(RegisterProprietarioRequest request) {
        if (usuarioRepository.existsByEmailAndTipo(
                request.getEmail().toLowerCase(), TipoUsuario.PROPRIETARIO)) {
            throw new IllegalArgumentException("E-mail já cadastrado como proprietário");
        }

        if (usuarioRepository.existsByCnpj(request.getCnpj())) {
            throw new IllegalArgumentException("CNPJ já cadastrado");
        }

        Usuario proprietario = Usuario.builder()
                .nome(request.getNome().trim())
                .email(request.getEmail().toLowerCase().trim())
                .senha(passwordEncoder.encode(request.getSenha()))
                .telefone(request.getTelefone())
                .cnpj(request.getCnpj())
                .nomeArena(request.getNomeArena().trim())
                .tipo(TipoUsuario.PROPRIETARIO)
                .build();

        usuarioRepository.save(proprietario);
        return gerarAuthResponse(proprietario);
    }

    /**
     * Login de usuário comum (USUARIO).
     * O frontend chama /auth/login para usuários.
     */
    public AuthResponse login(LoginRequest request) {
        return loginUsuario(request);
    }

    /**
     * Login de usuário comum (USUARIO).
     * O frontend chama /auth/login para usuários.
     */
    public AuthResponse loginUsuario(LoginRequest request) {
        return loginPorTipo(request, TipoUsuario.USUARIO);
    }

    /**
     * Login de proprietário (PROPRIETARIO).
     * O frontend chama /auth/proprietario/login para proprietários.
     */
    public AuthResponse loginProprietario(LoginRequest request) {
        return loginPorTipo(request, TipoUsuario.PROPRIETARIO);
    }

    private AuthResponse loginPorTipo(LoginRequest request, TipoUsuario tipo) {
        String email = request.getEmail().toLowerCase();
        String username = email + "|" + tipo.name();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, request.getSenha())
        );

        Usuario usuario = usuarioRepository.findByEmailAndTipo(email, tipo)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));

        return gerarAuthResponse(usuario);
    }

    private AuthResponse gerarAuthResponse(Usuario usuario) {
        String username = usuario.getEmail() + "|" + usuario.getTipo().name();
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        String token = jwtUtil.gerarToken(userDetails);

        return AuthResponse.builder()
                .token(token)
                .tipo("Bearer")
                .id(usuario.getId())
                .nome(usuario.getNome())
                .email(usuario.getEmail())
                .tipoUsuario(usuario.getTipo())
                .build();
    }
}