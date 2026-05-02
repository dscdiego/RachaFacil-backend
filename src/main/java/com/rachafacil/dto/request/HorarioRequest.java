package com.rachafacil.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.util.List;

@Data
public class HorarioRequest {

    @NotBlank(message = "Hora é obrigatória")
    private String hora;

    @NotNull(message = "Preço é obrigatório")
    @Positive(message = "Preço deve ser positivo")
    private Double preco;

    @NotEmpty(message = "Informe ao menos um dia")
    private List<String> dias;
}
