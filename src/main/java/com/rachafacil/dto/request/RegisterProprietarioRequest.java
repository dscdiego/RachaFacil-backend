package com.rachafacil.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterProprietarioRequest {

    @NotBlank(message = "Nome é obrigatório")
    @Size(min = 3, message = "Nome deve ter no mínimo 3 caracteres")
    private String nome;

    @NotBlank(message = "E-mail é obrigatório")
    @Email(message = "E-mail inválido")
    private String email;

    @NotBlank(message = "Telefone é obrigatório")
    private String telefone;

    @NotBlank(message = "CNPJ é obrigatório")
    @Pattern(regexp = "\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2}",
             message = "CNPJ inválido")
    private String cnpj;

    @NotBlank(message = "Nome da arena é obrigatório")
    private String nomeArena;

    @NotBlank(message = "Senha é obrigatória")
    @Size(min = 8, message = "Senha deve ter no mínimo 8 caracteres")
    @Pattern(
        regexp = "^(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*(),.?\":{}|<>_\\-\\[\\]/+=;']).{8,}$",
        message = "Senha deve ter 1 maiúscula, 1 número e 1 caractere especial"
    )
    private String senha;
}
