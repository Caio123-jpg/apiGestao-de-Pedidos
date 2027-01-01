package com.api.apigestorpedidos.Services;

import com.api.apigestorpedidos.Domain.Coupon.Coupon;
import com.api.apigestorpedidos.Domain.Order.Order;
import com.api.apigestorpedidos.Domain.Order.OrderRequestDTO;
import com.api.apigestorpedidos.Domain.Order.OrderResponseDTO;
import com.api.apigestorpedidos.Domain.Order.StatusPedido;
import com.api.apigestorpedidos.Domain.OrderItem.OrderItemRequestDTO;
import com.api.apigestorpedidos.Domain.Product.Product;
import com.api.apigestorpedidos.Repositories.CouponRepository;
import com.api.apigestorpedidos.Repositories.OrderRepository;
import com.api.apigestorpedidos.Repositories.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CouponRepository couponRepository;

    @Transactional
    public OrderResponseDTO cadastrarPedido(OrderRequestDTO dto) {
        Order order = Order.criar();
        for (OrderItemRequestDTO item : dto.itens()) {
            Product product = buscarProdutoPorId(item.produtoId());
            order.adicionarProduto(product, item.quantidade());
        }
        if (dto.cupomId() != null) {
            order.aplicarCupom(buscarCupomPorId(dto.cupomId()));
        }

        return new OrderResponseDTO(orderRepository.save(order));
    }

    @Transactional
    public List<OrderResponseDTO> listarPedidos() {
        return orderRepository.findAll()
                .stream()
                .map(OrderResponseDTO::new)
                .toList();
    }

    @Transactional
    public OrderResponseDTO buscarPorId(Long id) {
        return new OrderResponseDTO(buscarPedidoPorId(id));
    }

    @Transactional
    public OrderResponseDTO atualizarPedido(Long id, OrderRequestDTO dto) {
        Order order = buscarPedidoParaAtualizacao(id);
        Coupon coupon = dto.cupomId() == null ? null : buscarCupomParaAtualizacao(dto.cupomId());
        order.atualizarItens(buscarProdutos(dto.itens()), coupon);

        return new OrderResponseDTO(orderRepository.save(order));
    }

    @Transactional
    public OrderResponseDTO confirmarPedido(Long id) {
        Order order = buscarPedidoParaAtualizacao(id);
        bloquearProdutosDoPedido(order);
        bloquearCupomDoPedido(order);
        order.confirmar();
        return new OrderResponseDTO(order);
    }

    @Transactional
    public OrderResponseDTO cancelarPedido(Long id) {
        Order order = buscarPedidoParaAtualizacao(id);
        if (order.getStatus() == StatusPedido.CONFIRMADO) {
            bloquearProdutosDoPedido(order);
            bloquearCupomDoPedido(order);
        }
        order.cancelar();
        return new OrderResponseDTO(order);
    }

    @Transactional
    public void excluirPedido(Long id) {
        Order order = buscarPedidoParaAtualizacao(id);
        if (order.getStatus() != StatusPedido.ABERTO) {
            throw new IllegalStateException("Somente pedidos abertos podem ser excluídos.");
        }
        orderRepository.delete(order);
    }

    private Map<Product, Integer> buscarProdutos(List<OrderItemRequestDTO> itens) {
        Map<Long, Integer> quantidadesPorProduto = new LinkedHashMap<>();
        for (OrderItemRequestDTO item : itens) {
            quantidadesPorProduto.merge(
                    item.produtoId(),
                    item.quantidade(),
                    (quantidadeAtual, quantidadeNova) -> Math.addExact(quantidadeAtual, quantidadeNova)
            );
        }

        Map<Product, Integer> produtos = new LinkedHashMap<>();
        quantidadesPorProduto.forEach((produtoId, quantidade) ->
                produtos.put(buscarProdutoPorId(produtoId), quantidade)
        );
        return produtos;
    }

    private Order buscarPedidoPorId(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pedido não encontrado"));
    }

    private Order buscarPedidoParaAtualizacao(Long id) {
        return orderRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new EntityNotFoundException("Pedido não encontrado"));
    }

    private void bloquearProdutosDoPedido(Order order) {
        List<Long> productIds = order.getItens().stream()
                .map(item -> item.getProduct().getId())
                .distinct()
                .sorted()
                .toList();
        if (productIds.isEmpty()) {
            return;
        }

        List<Product> lockedProducts = productRepository.findAllByIdForUpdateInOrder(productIds);
        if (lockedProducts.size() != productIds.size()) {
            throw new EntityNotFoundException("Um ou mais produtos do pedido não foram encontrados");
        }
    }

    private void bloquearCupomDoPedido(Order order) {
        Coupon coupon = order.getCoupon();
        if (coupon != null) {
            couponRepository.findByIdForUpdate(coupon.getId())
                    .orElseThrow(() -> new EntityNotFoundException("Cupom não encontrado"));
        }
    }

    private Product buscarProdutoPorId(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Produto não encontrado"));
    }

    private Coupon buscarCupomPorId(Long id) {
        return couponRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cupom não encontrado"));
    }

    private Coupon buscarCupomParaAtualizacao(Long id) {
        return couponRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new EntityNotFoundException("Cupom não encontrado"));
    }
}
