package com.api.apigestorpedidos.Domain.Product;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProductRequestDTO(
        @NotBlank(message = "O nome é obrigatório!")
        @Size(max = 120, message = "No máximo 120 caracteres!")
        String name,

        @NotNull(message = "O preço é obrigatório!")
        @DecimalMin(value = "0.00", message = "O preço não pode ser negativo")
        @Digits(integer = 8, fraction = 2)
        BigDecimal preco,

        @NotNull(message = "A data de registro é obrigatória.")
        LocalDate dataDeRegistro,

        @PositiveOrZero(message = "O estoque não pode ser negativo.")
        int estoque
) {

}
