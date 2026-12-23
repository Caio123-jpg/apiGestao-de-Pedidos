package com.api.apigestorpedidos.Domain.OrderItem;

import com.api.apigestorpedidos.Domain.Product.Product;
import com.api.apigestorpedidos.Domain.Order.Order;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido_item")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderItem {

    @EmbeddedId
    private OrderItemId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("pedidoId")
    @JoinColumn(name = "pedido_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("produtoId")
    @JoinColumn(name = "produto_id", nullable = false)
    private Product product;

    @Positive(message = "A quantidade deve ser maior que zero.")
    @Column(name = "quantidade", nullable = false)
    private int quantidade;

    @NotNull
    @DecimalMin(value = "0.00")
    @Column(name = "preco_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoUnitario;

    public OrderItem(Order order, Product product, int quantidade) {
        this.order = order;
        this.product = product;
        this.quantidade = quantidade;
        this.precoUnitario = product.getPreco();
    }

    public BigDecimal getSubtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }
}
