package com.api.apigestorpedidos.Domain.Product;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Check;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "produto")
@Check(name = "ck_produto_estoque_nao_negativo", constraints = "estoque >= 0")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome precisa ser registrado.")
    @Size(max = 120)
    @Column(name = "nome", nullable = false, length = 120)
    private String name;

    @NotNull(message = "O preço precisa ser registrado.")
    @DecimalMin(value = "0.00", message = "O preço não pode ser negativo")
    @Digits(integer = 8, fraction = 2)
    @Column(name = "preco", nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @NotNull(message = "A data de registro é obrigatória.")
    @Column(name = "data_registro", nullable = false)
    private LocalDate dataDeRegistro;

    @PositiveOrZero(message = "O estoque não pode ser negativo.")
    @Column(name = "estoque", nullable = false)
    private int estoque;

    @Version
    private long version;

    public Product(String name, BigDecimal preco, LocalDate dataDeRegistro, int estoque) {
        this.name = Objects.requireNonNull(name, "O nome é obrigatório.").trim();
        this.preco = Objects.requireNonNull(preco, "O preço é obrigatório.");
        this.dataDeRegistro = Objects.requireNonNull(dataDeRegistro, "A data de registro é obrigatória.");
        if (this.name.isBlank() || this.name.length() > 120) {
            throw new IllegalArgumentException("O nome deve ter entre 1 e 120 caracteres.");
        }
        if (preco.signum() < 0 || preco.scale() > 2 || preco.precision() - preco.scale() > 8) {
            throw new IllegalArgumentException("O preço deve ser não negativo e ter no máximo duas casas decimais.");
        }
        if (estoque < 0) {
            throw new IllegalArgumentException("O estoque não pode ser negativo.");
        }
        this.estoque = estoque;
    }

    public void validarDisponibilidade(int quantidade) {
        validarQuantidadePositiva(quantidade);
        if (estoque < quantidade) {
            throw new IllegalStateException("Estoque insuficiente para o produto: " + name);
        }
    }

    public void retirarEstoque(int quantidade) {
        validarDisponibilidade(quantidade);
        estoque -= quantidade;
    }

    public void reporEstoque(int quantidade) {
        validarQuantidadePositiva(quantidade);
        estoque = Math.addExact(estoque, quantidade);
    }

    private void validarQuantidadePositiva(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
    }

    public void atualizarDados(String name, BigDecimal preco, int estoque){
        this.name = name;
        this.preco = preco;
        this.estoque = estoque;
    }
}
