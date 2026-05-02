package com.rachafacil.repository;

import com.rachafacil.entity.TipoUsuario;
import com.rachafacil.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    Optional<Usuario> findByEmailAndTipo(String email, TipoUsuario tipo);
    boolean existsByEmail(String email);
    boolean existsByEmailAndTipo(String email, TipoUsuario tipo);
    boolean existsByCnpj(String cnpj);
    java.util.List<Usuario> findByTipo(TipoUsuario tipo);
}
