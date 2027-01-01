package com.api.apigestorpedidos.Domain.Order;

import com.api.apigestorpedidos.Domain.Coupon.Coupon;
import com.api.apigestorpedidos.Domain.Coupon.TipoDesconto;
import com.api.apigestorpedidos.Domain.Product.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OrderDomainTest {

    @Test
    void confirmationConsumesStockAndCouponOnlyOnceAndCancellationRestoresBoth() {
        Product product = new Product("Café", new BigDecimal("10.00"), LocalDate.now(), 5);
        Coupon coupon = new Coupon(
                "bemvindo",
                new BigDecimal("10"),
                TipoDesconto.PERCENTUAL,
                new BigDecimal("15.00"),
                LocalDate.now().plusDays(1),
                1
        );
        Order order = Order.criar();
        order.adicionarProduto(product, 1);
        order.adicionarProduto(product, 1);
        order.aplicarCupom(coupon);

        assertEquals(1, order.getItens().size());
        assertEquals(2, order.getItens().get(0).getQuantidade());
        assertEquals(new BigDecimal("20.00"), order.getSubTotal());
        assertEquals(new BigDecimal("2.00"), order.getDescontoAplicado());
        assertEquals(new BigDecimal("18.00"), order.getValorFinal());

        order.confirmar();
        assertEquals(3, product.getEstoque());
        assertEquals(1, coupon.getQuantidadeDeUsos());
        assertThrows(IllegalStateException.class, order::confirmar);

        order.cancelar();
        assertEquals(5, product.getEstoque());
        assertEquals(0, coupon.getQuantidadeDeUsos());
        assertThrows(IllegalStateException.class, order::cancelar);
    }

    @Test
    void confirmationRejectsInsufficientStockWithoutChangingStock() {
        Product available = new Product("Café", new BigDecimal("10.00"), LocalDate.now(), 5);
        Product unavailable = new Product("Chá", new BigDecimal("8.00"), LocalDate.now(), 1);
        Coupon coupon = new Coupon(
                "estoque-insuficiente", new BigDecimal("5.00"), TipoDesconto.VALOR,
                BigDecimal.ZERO, LocalDate.now().plusDays(1), 1
        );
        Order order = Order.criar();
        order.adicionarProduto(available, 1);
        order.adicionarProduto(unavailable, 2);
        order.aplicarCupom(coupon);

        assertThrows(IllegalStateException.class, order::confirmar);
        assertEquals(5, available.getEstoque());
        assertEquals(1, unavailable.getEstoque());
        assertEquals(0, coupon.getQuantidadeDeUsos());
        assertEquals(StatusPedido.ABERTO, order.getStatus());
    }

    @Test
    void updatingOpenOrderReplacesItemsAndRecalculatesSubtotal() {
        Product coffee = produtoMock(1L, "10.00");
        Product tea = produtoMock(2L, "8.00");
        Product cake = produtoMock(3L, "2.00");
        Order order = Order.criar();
        order.adicionarProduto(coffee, 1);
        order.adicionarProduto(tea, 1);

        order.atualizarItens(Map.of(coffee, 2, cake, 3), null);

        assertEquals(2, order.getItens().size());
        assertEquals(2, order.getItens().get(0).getQuantidade());
        assertEquals(3, order.getItens().get(1).getQuantidade());
        assertEquals(new BigDecimal("26.00"), order.getSubTotal());
    }

    @Test
    void couponRejectsExpiredAndExhaustedUsesAndOrdersBelowMinimum() {
        Coupon expired = new Coupon(
                "expirado", new BigDecimal("5.00"), TipoDesconto.VALOR,
                BigDecimal.ZERO, LocalDate.now().minusDays(1), 1
        );
        assertThrows(IllegalStateException.class,
                () -> expired.validarAplicacao(new BigDecimal("20.00"), LocalDate.now()));

        Coupon oneUse = new Coupon(
                "limitado", new BigDecimal("5.00"), TipoDesconto.VALOR,
                new BigDecimal("20.00"), LocalDate.now(), 1
        );
        assertThrows(IllegalStateException.class,
                () -> oneUse.validarAplicacao(new BigDecimal("19.99"), LocalDate.now()));
        oneUse.registrarUso(new BigDecimal("20.00"), LocalDate.now());
        assertThrows(IllegalStateException.class,
                () -> oneUse.validarAplicacao(new BigDecimal("20.00"), LocalDate.now()));

        assertThrows(IllegalArgumentException.class,
                () -> new Coupon("invalido", new BigDecimal("100.01"),
                        TipoDesconto.PERCENTUAL, BigDecimal.ZERO, LocalDate.now(), 1));
    }

    private Product produtoMock(Long id, String preco) {
        Product product = mock(Product.class);
        when(product.getId()).thenReturn(id);
        when(product.getPreco()).thenReturn(new BigDecimal(preco));
        return product;
    }
}
