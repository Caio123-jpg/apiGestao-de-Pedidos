package com.api.apigestorpedidos.Services;

import com.api.apigestorpedidos.Domain.Coupon.Coupon;
import com.api.apigestorpedidos.Domain.Coupon.TipoDesconto;
import com.api.apigestorpedidos.Domain.Order.OrderRequestDTO;
import com.api.apigestorpedidos.Domain.Order.OrderResponseDTO;
import com.api.apigestorpedidos.Domain.Order.StatusPedido;
import com.api.apigestorpedidos.Domain.OrderItem.OrderItemRequestDTO;
import com.api.apigestorpedidos.Domain.Product.Product;
import com.api.apigestorpedidos.Repositories.CouponRepository;
import com.api.apigestorpedidos.Repositories.OrderRepository;
import com.api.apigestorpedidos.Repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
class OrderConcurrencyIntegrationTest {

    private final OrderService orderService;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CouponRepository couponRepository;

    @Test
    void concurrentConfirmationsCannotOversellProductStock() throws Exception {
        Product product = criarProduto(1);
        Long firstOrderId = criarPedido(product, null);
        Long secondOrderId = criarPedido(product, null);

        try {
            List<Boolean> outcomes = confirmarEmParalelo(firstOrderId, secondOrderId);

            assertEquals(1, outcomes.stream().filter(Boolean::booleanValue).count());
            assertEquals(0, productRepository.findById(product.getId()).orElseThrow().getEstoque());
            assertEquals(1, orderRepository.findAllById(List.of(firstOrderId, secondOrderId)).stream()
                    .filter(order -> order.getStatus() == StatusPedido.CONFIRMADO)
                    .count());
        } finally {
            limpar(List.of(firstOrderId, secondOrderId), List.of(product.getId()), null);
        }
    }

    @Test
    void concurrentOrdersWithReversedProductOrderDoNotDeadlock() throws Exception {
        Product firstProduct = criarProduto(1);
        Product secondProduct = criarProduto(1);
        Long firstOrderId = criarPedido(List.of(
                new OrderItemRequestDTO(firstProduct.getId(), 1),
                new OrderItemRequestDTO(secondProduct.getId(), 1)
        ), null);
        Long secondOrderId = criarPedido(List.of(
                new OrderItemRequestDTO(secondProduct.getId(), 1),
                new OrderItemRequestDTO(firstProduct.getId(), 1)
        ), null);

        try {
            List<Boolean> outcomes = confirmarEmParalelo(firstOrderId, secondOrderId);

            assertEquals(1, outcomes.stream().filter(Boolean::booleanValue).count());
            assertEquals(0, productRepository.findById(firstProduct.getId()).orElseThrow().getEstoque());
            assertEquals(0, productRepository.findById(secondProduct.getId()).orElseThrow().getEstoque());
        } finally {
            limpar(
                    List.of(firstOrderId, secondOrderId),
                    List.of(firstProduct.getId(), secondProduct.getId()),
                    null
            );
        }
    }

    @Test
    void concurrentConfirmationsCannotExceedCouponUsageLimit() throws Exception {
        Product product = criarProduto(2);
        Coupon coupon = couponRepository.saveAndFlush(new Coupon(
                "concorrencia-" + UUID.randomUUID(),
                new BigDecimal("10.00"),
                TipoDesconto.PERCENTUAL,
                BigDecimal.ZERO,
                LocalDate.now().plusDays(1),
                1
        ));
        Long firstOrderId = criarPedido(product, coupon.getId());
        Long secondOrderId = criarPedido(product, coupon.getId());

        try {
            List<Boolean> outcomes = confirmarEmParalelo(firstOrderId, secondOrderId);

            assertEquals(1, outcomes.stream().filter(Boolean::booleanValue).count());
            assertEquals(1, couponRepository.findById(coupon.getId()).orElseThrow().getQuantidadeDeUsos());
            assertEquals(1, productRepository.findById(product.getId()).orElseThrow().getEstoque());
        } finally {
            limpar(List.of(firstOrderId, secondOrderId), List.of(product.getId()), coupon.getId());
        }
    }

    private Product criarProduto(int estoque) {
        return productRepository.saveAndFlush(new Product(
                "Concorrencia-" + UUID.randomUUID(),
                new BigDecimal("10.00"),
                LocalDate.now(),
                estoque
        ));
    }

    private Long criarPedido(Product product, Long couponId) {
        return criarPedido(List.of(new OrderItemRequestDTO(product.getId(), 1)), couponId);
    }

    private Long criarPedido(List<OrderItemRequestDTO> items, Long couponId) {
        OrderResponseDTO order = orderService.cadastrarPedido(new OrderRequestDTO(couponId, items));
        return order.id();
    }

    private List<Boolean> confirmarEmParalelo(Long firstOrderId, Long secondOrderId) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<Boolean> first = executor.submit(() -> confirmar(firstOrderId, ready, start));
            Future<Boolean> second = executor.submit(() -> confirmar(secondOrderId, ready, start));

            assertTrue(ready.await(10, TimeUnit.SECONDS), "As duas requisições não ficaram prontas");
            start.countDown();
            return List.of(first.get(30, TimeUnit.SECONDS), second.get(30, TimeUnit.SECONDS));
        } finally {
            start.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        }
    }

    private boolean confirmar(Long orderId, CountDownLatch ready, CountDownLatch start) throws Exception {
        ready.countDown();
        if (!start.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("A barreira de concorrência expirou");
        }
        try {
            orderService.confirmarPedido(orderId);
            return true;
        } catch (IllegalStateException conflict) {
            return false;
        }
    }

    private void limpar(List<Long> orderIds, List<Long> productIds, Long couponId) {
        orderRepository.deleteAll(orderRepository.findAllById(orderIds));
        orderRepository.flush();
        if (couponId != null) {
            couponRepository.deleteById(couponId);
        }
        productRepository.deleteAllById(productIds);
    }
}
