package com.rachafacil.security;

import com.rachafacil.entity.TipoUsuario;
import com.rachafacil.entity.Usuario;
import com.rachafacil.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    /**
     * O username agora segue o formato "email|TIPO" (ex: "joao@email.com|USUARIO")
     * Isso permite que o mesmo e-mail exista como USUARIO e como PROPRIETARIO.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String[] partes = username.split("\\|");
        if (partes.length != 2) {
            throw new UsernameNotFoundException("Formato inválido de username: " + username);
        }

        String email = partes[0];
        TipoUsuario tipo;
        try {
            tipo = TipoUsuario.valueOf(partes[1]);
        } catch (IllegalArgumentException e) {
            throw new UsernameNotFoundException("Tipo de usuário inválido: " + partes[1]);
        }

        Usuario usuario = usuarioRepository.findByEmailAndTipo(email, tipo)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuário não encontrado: " + email + " / " + tipo));

        return new org.springframework.security.core.userdetails.User(
                // username usado em todo o Spring Security também no formato email|TIPO
                email + "|" + tipo.name(),
                usuario.getSenha(),
                List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getTipo().name()))
        );
    }
}
