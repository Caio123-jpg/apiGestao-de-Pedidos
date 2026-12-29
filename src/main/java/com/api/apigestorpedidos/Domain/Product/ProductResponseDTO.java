package com.api.apigestorpedidos.Domain.Product;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProductResponseDTO(
        Long id,
        String nome,
        BigDecimal preco,
        LocalDate dataDeRegistro,
        int estoque
) {
    public ProductResponseDTO(Product product){
        this(
                product.getId(),
                product.getName(),
                product.getPreco(),
                product.getDataDeRegistro(),
                product.getEstoque()
        );
    }
}
