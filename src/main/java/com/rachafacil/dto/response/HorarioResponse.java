package com.rachafacil.dto.response;

import com.rachafacil.entity.StatusHorario;
import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class HorarioResponse {
    private Long id;
    private String hora;
    private Double preco;
    private StatusHorario status;
    private List<String> dias;
}
