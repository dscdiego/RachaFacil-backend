package com.rachafacil.dto.response;

import com.rachafacil.entity.TipoUsuario;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AuthResponse {
    private String token;
    private String tipo;
    private Long id;
    private String nome;
    private String email;
    private TipoUsuario tipoUsuario;
}
