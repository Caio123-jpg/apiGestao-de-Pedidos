package com.api.apigestorpedidos.Domain.Order;

import com.api.apigestorpedidos.Domain.Coupon.Coupon;
import com.api.apigestorpedidos.Domain.OrderItem.OrderItem;
import com.api.apigestorpedidos.Domain.Product.Product;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "pedido")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cupom_id", nullable = false)
    private Coupon coupon;

    @NotNull(message =  "O subtotal precisa ser registrado.")
    @DecimalMin(value = "0.01", message = "O subtotal deve ser maior que zero.")
    @Column(name = "subtotal", nullable = false, precision = 10, scale = 2)
    private BigDecimal subTotal;

    @NotNull(message =  "O desconto aplicado precisa ser registrado.")
    @DecimalMin(value = "0.01", message = "O desconto deve ser maior que zero.")
    @Column(name = "desconto_aplicado", nullable = false, precision = 10, scale = 2)
    private BigDecimal descontoAplicado;

    @NotNull(message =  "O valor final do produto precisa ser registrado.")
    @DecimalMin(value = "0.01", message = "O valor final deve ser maior que zero.")
    @Column(name = "valorFinal", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorFinal;

    @NotNull(message =  "A data de criação do pedido precisa ser registrado.")
    @Column(name = "criado_em", nullable = false)
    private LocalDate criadoEm;

    private List<OrderItem> itens;

    public Order(BigDecimal subTotal, BigDecimal descontoAplicado, BigDecimal valorFinal, LocalDate criadoEm){
        this.subTotal = subTotal;
        this.descontoAplicado = descontoAplicado;
        this.valorFinal = valorFinal;
        this.criadoEm = criadoEm;
    }

    public void adicionarProduto(Product product, int quantidade) {
        OrderItem item = new OrderItem(this, product, quantidade);
        this.itens.add(item);
        recalcularTotais();
    }

    public void aplicarCupom(Coupon coupon) {
        this.coupon = coupon;
        recalcularTotais();
    }

    private void recalcularTotais() {
        this.subTotal = itens.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (coupon == null) {
            this.descontoAplicado = BigDecimal.ZERO;
        } else if (coupon.getTipoDesconto().name().equals("VALOR")) {
            this.descontoAplicado = coupon.getDesconto().min(this.subTotal);
        } else {
            this.descontoAplicado = this.subTotal
                    .multiply(coupon.getDesconto())
                    .divide(BigDecimal.valueOf(100));
        }

        this.valorFinal = this.subTotal.subtract(this.descontoAplicado).max(BigDecimal.ZERO);
    }
}
