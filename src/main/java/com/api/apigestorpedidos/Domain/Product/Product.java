package com.api.apigestorpedidos.Domain.Product;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table (name =  "produto")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message =  "O nome precisa ser registrado.")
    @Size(max = 120)
    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @NotNull(message =  "O preço precisa ser registrado.")
    @DecimalMin(value = "0.00", message = "O preço não pode ser negativo")
    @Column(name = "preco", nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @NotNull(message =  "A data precisa ser registrado.")
    @Column(name = "data_registro", nullable = false)
    private LocalDate dataDeRegistro;


    public Product(String name, BigDecimal preco, LocalDate dataDeRegistro){
        this.name = name;
        this.preco = preco;
        this.dataDeRegistro = dataDeRegistro;
    }


}
