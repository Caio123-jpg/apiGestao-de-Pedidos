package com.api.apigestorpedidos.Domain.Coupon;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CouponRequestDTO(
        @NotBlank(message = "O código precisa ser válido!")
        @Size(max = 60)
        String codigo,

        @NotNull
        @DecimalMin(value = "0.01", message = "O desconto deve ser maior que zero.")
        @Digits(integer = 8, fraction = 2)
        BigDecimal desconto,

        @NotNull
        TipoDesconto tipoDesconto,

        @NotNull
        @DecimalMin(value = "0.00")
        @Digits(integer = 8, fraction = 2)
        BigDecimal valorMinimoPedido,

        @NotNull
        @FutureOrPresent(message = "A data de validade não pode estar no passado.")
        LocalDate dataDeValidade,

        @Positive(message = "O limite de usos deve ser maior que zero.")
        int limiteDeUsos
) {
    @AssertTrue(message = "O desconto percentual não pode exceder 100%.")
    public boolean isPercentualValido() {
        return tipoDesconto != TipoDesconto.PERCENTUAL
                || desconto == null
                || desconto.compareTo(BigDecimal.valueOf(100)) <= 0;
    }
}
