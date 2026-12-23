package com.api.apigestorpedidos.Domain.Coupon;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "cupom")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "O código precisa ser válido!")
    @Size(max = 60)
    @Column(name =  "codigo", nullable = false, unique = true, length = 60)
    private String codigo;

    @NotNull
    @DecimalMin(value = "0.01", message = "O desconto deve ser maior que zero.")
    @Column(name = "desconto", nullable = false, precision = 10, scale = 2)
    private BigDecimal desconto;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_desconto", nullable = false, length = 20)
    private TipoDesconto tipoDesconto;

    @NotNull
    @FutureOrPresent(message = "A data de validade não pode estar no passado.")
    @Column(name = "data_de_validade", nullable = false)
    private LocalDate dataDeValidade;

    @Positive(message = "O limite de usos deve ser maior que zero.")
    @Column(name = "limite_usos")
    private int limiteDeUsos;

    @PositiveOrZero
    @Column(name = "quantidade_de_usos", nullable = false)
    private int quantidadeDeUsos;

    public Coupon(String codigo,
                 BigDecimal desconto,
                 LocalDate dataDeValidade,
                 int limiteDeUsos,
                 int quantidadeDeUsos)
    {
        this.codigo = codigo;
        this.desconto = desconto;
        this.dataDeValidade = dataDeValidade;
        this.limiteDeUsos = limiteDeUsos;
        this.quantidadeDeUsos = 0;
    }
}
