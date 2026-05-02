package com.rachafacil.dto.response;

import com.rachafacil.entity.StatusArena;
import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ArenaResponse {
    private Long id;
    private String nome;
    private String localidade;
    private String logradouro;
    private String promocao;
    private Double precoBase;
    private Double rating;
    private Integer totalAvaliacoes;
    private StatusArena status;
    private Boolean destaque;
    private List<String> esportes;
    private List<String> fotos;
    private Long proprietarioId;
    private String nomeProprietario;
    private List<HorarioResponse> horarios;
}
