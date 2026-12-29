package com.api.apigestorpedidos.Domain.Order;

import com.api.apigestorpedidos.Domain.OrderItem.OrderItemResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record OrderResponseDTO(
        Long id,
        Long cupomId,
        StatusPedido status,
        BigDecimal subTotal,
        BigDecimal descontoAplicado,
        BigDecimal valorFinal,
        LocalDate criadoEm,
        List<OrderItemResponseDTO> itens
) {
    public OrderResponseDTO(Order order){
        this(
                order.getId(),
                order.getCoupon() == null ? null : order.getCoupon().getId(),
                order.getStatus(),
                order.getSubTotal(),
                order.getDescontoAplicado(),
                order.getValorFinal(),
                order.getCriadoEm(),
                order.getItens().stream().map(OrderItemResponseDTO::new).toList()
        );
    }
}
