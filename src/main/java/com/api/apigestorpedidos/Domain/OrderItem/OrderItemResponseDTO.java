package com.api.apigestorpedidos.Domain.OrderItem;

import java.math.BigDecimal;

public record OrderItemResponseDTO(
        Long produtoId,
        String nomeProduto,
        int quantidade,
        BigDecimal precoUnitario,
        BigDecimal subtotal
) {
    public OrderItemResponseDTO(OrderItem orderItem){
        this(
                orderItem.getProduct().getId(),
                orderItem.getProduct().getName(),
                orderItem.getQuantidade(),
                orderItem.getPrecoUnitario(),
                orderItem.getSubtotal()
        );
    }
}
