package com.rachafacil.dto.request;

import com.rachafacil.entity.FormaPagamento;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class ReservaRequest {

    @NotNull(message = "Arena é obrigatória")
    private Long arenaId;

    @NotNull(message = "Horário é obrigatório")
    private Long horarioId;

    @NotNull(message = "Data é obrigatória")
    @Future(message = "A data deve ser futura")
    private LocalDate data;

    @NotNull(message = "Forma de pagamento é obrigatória")
    private FormaPagamento formaPagamento;

    private String cupom;
}
