package com.api.apigestorpedidos.Domain.OrderItem;

import com.api.apigestorpedidos.Domain.Order.Order;
import com.api.apigestorpedidos.Domain.Product.Product;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Check;

import java.math.BigDecimal;

@Entity
@Table(name = "pedido_item")
@Check(name = "ck_pedido_item_quantidade_positiva", constraints = "quantidade > 0")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderItem {

    @EmbeddedId
    private OrderItemId id = new OrderItemId();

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
    @Digits(integer = 8, fraction = 2)
    @Column(name = "preco_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoUnitario;

    public OrderItem(Order order, Product product, int quantidade) {
        if (order == null || product == null) {
            throw new IllegalArgumentException("Pedido e produto são obrigatórios.");
        }
        validarQuantidade(quantidade);
        this.order = order;
        this.product = product;
        this.quantidade = quantidade;
        this.precoUnitario = product.getPreco();
    }

    public void adicionarQuantidade(int quantidade) {
        validarQuantidade(quantidade);
        this.quantidade = Math.addExact(this.quantidade, quantidade);
    }

    public void atualizarQuantidade(int quantidade) {
        validarQuantidade(quantidade);
        this.quantidade = quantidade;
    }

    public BigDecimal getSubtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }

    private void validarQuantidade(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
    }
}
