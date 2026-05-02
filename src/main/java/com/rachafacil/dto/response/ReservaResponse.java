package com.rachafacil.dto.response;

import com.rachafacil.entity.FormaPagamento;
import com.rachafacil.entity.StatusReserva;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ReservaResponse {
    private Long id;
    private String nomeArena;
    private String localidadeArena;
    private String horario;
    private LocalDate data;
    private Double valor;
    private Double desconto;
    private Double valorFinal;
    private StatusReserva status;
    private FormaPagamento formaPagamento;
    private String cupom;
    private LocalDateTime criadoEm;
}
