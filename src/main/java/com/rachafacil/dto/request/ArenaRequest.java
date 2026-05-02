package com.rachafacil.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.util.List;

@Data
public class ArenaRequest {

    @NotBlank(message = "Nome é obrigatório")
    private String nome;

    @NotBlank(message = "Localidade é obrigatória")
    private String localidade;

    @NotBlank(message = "Logradouro é obrigatório")
    private String logradouro;

    private String promocao;

    @NotNull(message = "Preço base é obrigatório")
    @Positive(message = "Preço deve ser positivo")
    private Double precoBase;

    @NotEmpty(message = "Informe ao menos um esporte")
    private List<String> esportes;

    private List<String> fotos;
}
