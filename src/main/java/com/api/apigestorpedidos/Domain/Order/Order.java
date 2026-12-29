package com.api.apigestorpedidos.Domain.Order;

import com.api.apigestorpedidos.Domain.Coupon.Coupon;
import com.api.apigestorpedidos.Domain.OrderItem.OrderItem;
import com.api.apigestorpedidos.Domain.Product.Product;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Entity
@Table(name = "pedido")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Order {

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cupom_id")
    private Coupon coupon;

    @NotNull
    @DecimalMin(value = "0.00")
    @Digits(integer = 8, fraction = 2)
    @Column(name = "subtotal", nullable = false, precision = 10, scale = 2)
    private BigDecimal subTotal = ZERO;

    @NotNull
    @DecimalMin(value = "0.00")
    @Digits(integer = 8, fraction = 2)
    @Column(name = "desconto_aplicado", nullable = false, precision = 10, scale = 2)
    private BigDecimal descontoAplicado = ZERO;

    @NotNull
    @DecimalMin(value = "0.00")
    @Digits(integer = 8, fraction = 2)
    @Column(name = "valor_final", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorFinal = ZERO;

    @NotNull
    @Column(name = "criado_em", nullable = false)
    private LocalDate criadoEm = LocalDate.now();

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusPedido status = StatusPedido.ABERTO;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> itens = new ArrayList<>();

    @Version
    private long version;

    public static Order criar() {
        return new Order();
    }

    public void adicionarProduto(Product product, int quantidade) {
        garantirAberto();
        Objects.requireNonNull(product, "O produto é obrigatório.");
        OrderItem itemExistente = itens.stream()
                .filter(item -> mesmoProduto(item.getProduct(), product))
                .findFirst()
                .orElse(null);
        if (itemExistente == null) {
            itens.add(new OrderItem(this, product, quantidade));
        } else {
            itemExistente.adicionarQuantidade(quantidade);
        }
        recalcularTotais();
    }

    public void atualizarItens(Map<Product, Integer> itensAtualizados, Coupon coupon) {
        garantirAberto();
        Objects.requireNonNull(itensAtualizados, "Os itens do pedido são obrigatórios.");
        if (itensAtualizados.isEmpty()) {
            throw new IllegalArgumentException("O pedido precisa ter pelo menos um item.");
        }

        Map<Long, ItemAtualizado> itensPorProduto = new LinkedHashMap<>();
        BigDecimal novoSubtotal = ZERO;
        for (Map.Entry<Product, Integer> entrada : itensAtualizados.entrySet()) {
            Product product = Objects.requireNonNull(entrada.getKey(), "O produto é obrigatório.");
            int quantidade = Objects.requireNonNull(entrada.getValue(), "A quantidade é obrigatória.");
            if (product.getId() == null) {
                throw new IllegalArgumentException("O produto precisa estar cadastrado.");
            }
            if (quantidade <= 0) {
                throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
            }
            if (itensPorProduto.putIfAbsent(product.getId(), new ItemAtualizado(product, quantidade)) != null) {
                throw new IllegalArgumentException("O produto não pode aparecer mais de uma vez.");
            }

            OrderItem itemExistente = itens.stream()
                    .filter(item -> mesmoProduto(item.getProduct(), product))
                    .findFirst()
                    .orElse(null);
            BigDecimal precoUnitario = itemExistente == null
                    ? product.getPreco()
                    : itemExistente.getPrecoUnitario();
            novoSubtotal = novoSubtotal.add(precoUnitario.multiply(BigDecimal.valueOf(quantidade)));
        }

        if (coupon != null) {
            coupon.validarAplicacao(novoSubtotal, LocalDate.now());
        }

        Iterator<OrderItem> iterator = itens.iterator();
        while (iterator.hasNext()) {
            OrderItem itemExistente = iterator.next();
            ItemAtualizado itemAtualizado = itensPorProduto.remove(itemExistente.getProduct().getId());
            if (itemAtualizado == null) {
                iterator.remove();
            } else {
                itemExistente.atualizarQuantidade(itemAtualizado.quantidade());
            }
        }
        itensPorProduto.values().forEach(item ->
                itens.add(new OrderItem(this, item.product(), item.quantidade()))
        );
        this.coupon = coupon;
        recalcularTotais();
    }

    public void aplicarCupom(Coupon coupon) {
        garantirAberto();
        if (coupon != null) {
            coupon.validarAplicacao(subTotal, LocalDate.now());
        }
        this.coupon = coupon;
        recalcularTotais();
    }

    public void confirmar() {
        garantirAberto();
        if (itens.isEmpty()) {
            throw new IllegalStateException("Não é possível confirmar um pedido sem itens.");
        }
        if (coupon != null) {
            coupon.validarAplicacao(subTotal, LocalDate.now());
        }
        itens.forEach(item -> item.getProduct().validarDisponibilidade(item.getQuantidade()));
        itens.forEach(item -> item.getProduct().retirarEstoque(item.getQuantidade()));
        if (coupon != null) {
            coupon.registrarUso(subTotal, LocalDate.now());
        }
        status = StatusPedido.CONFIRMADO;
    }

    public void cancelar() {
        if (status == StatusPedido.CANCELADO) {
            throw new IllegalStateException("O pedido já está cancelado.");
        }
        if (status == StatusPedido.CONFIRMADO) {
            itens.forEach(item -> item.getProduct().reporEstoque(item.getQuantidade()));
            if (coupon != null) {
                coupon.estornarUso();
            }
        }
        status = StatusPedido.CANCELADO;
    }

    public List<OrderItem> getItens() {
        return Collections.unmodifiableList(itens);
    }

    private void recalcularTotais() {
        this.subTotal = itens.stream()
                .map(OrderItem::getSubtotal)
                .reduce(ZERO, BigDecimal::add);
        this.descontoAplicado = coupon == null
                ? ZERO
                : coupon.calcularDesconto(subTotal);
        this.valorFinal = subTotal.subtract(descontoAplicado);
    }

    private void garantirAberto() {
        if (status != StatusPedido.ABERTO) {
            throw new IllegalStateException("Somente pedidos abertos podem ser alterados.");
        }
    }

    private boolean mesmoProduto(Product primeiro, Product segundo) {
        if (primeiro.getId() != null && segundo.getId() != null) {
            return primeiro.getId().equals(segundo.getId());
        }
        return primeiro == segundo;
    }

    private record ItemAtualizado(Product product, int quantidade) {
    }
}
