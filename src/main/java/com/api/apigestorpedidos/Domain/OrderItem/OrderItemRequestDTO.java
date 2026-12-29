package com.api.apigestorpedidos.Domain.OrderItem;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderItemRequestDTO(
        @NotNull
        @Positive
        Long produtoId,

        @Positive(message = "A quantidade deve ser maior que zero.")
        int quantidade
) {
}
