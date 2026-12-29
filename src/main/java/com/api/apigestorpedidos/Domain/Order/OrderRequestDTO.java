package com.api.apigestorpedidos.Domain.Order;

import com.api.apigestorpedidos.Domain.OrderItem.OrderItemRequestDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record OrderRequestDTO(
        @Positive
        Long cupomId,

        @NotEmpty(message = "O pedido precisa ter pelo menos um item.")
        List<@Valid OrderItemRequestDTO> itens
) {
}
