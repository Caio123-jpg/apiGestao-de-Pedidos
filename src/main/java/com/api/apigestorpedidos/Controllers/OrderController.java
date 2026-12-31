package com.api.apigestorpedidos.Controllers;

import com.api.apigestorpedidos.Domain.Order.OrderRequestDTO;
import com.api.apigestorpedidos.Domain.Order.OrderResponseDTO;
import com.api.apigestorpedidos.Services.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponseDTO cadastrarPedido(@RequestBody @Valid OrderRequestDTO dto) {
        return orderService.cadastrarPedido(dto);
    }

    @GetMapping
    public List<OrderResponseDTO> listarPedidos() {
        return orderService.listarPedidos();
    }

    @GetMapping("/{id}")
    public OrderResponseDTO buscarPedido(@PathVariable Long id) {
        return orderService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public OrderResponseDTO atualizarPedido(@PathVariable Long id, @RequestBody @Valid OrderRequestDTO dto) {
        return orderService.atualizarPedido(id, dto);
    }

    @PostMapping("/{id}/confirmar")
    public OrderResponseDTO confirmarPedido(@PathVariable Long id) {
        return orderService.confirmarPedido(id);
    }

    @PostMapping("/{id}/cancelar")
    public OrderResponseDTO cancelarPedido(@PathVariable Long id) {
        return orderService.cancelarPedido(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirPedido(@PathVariable Long id) {
        orderService.excluirPedido(id);
    }
}
