package com.rachafacil.dto.response;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DashboardResponse {
    private Long reservasHoje;
    private Double faturamentoDia;
    private Long arenasAtivas;
    private Long horariosDisponiveis;
    private Double faturamentoMes;
    private Long reservasConfirmadasMes;
    private Double pendencias;
    private List<ReservaResponse> ultimasReservas;
}
