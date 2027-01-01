package com.api.apigestorpedidos.Domain.Coupon;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Check;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;

@Entity
@Table(name = "cupom")
@Check(name = "ck_cupom_uso_dentro_limite",
        constraints = "limite_usos > 0 AND quantidade_de_usos >= 0 AND quantidade_de_usos <= limite_usos")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O código precisa ser válido!")
    @Size(max = 60)
    @Column(name = "codigo", nullable = false, unique = true, length = 60)
    private String codigo;

    @NotNull
    @DecimalMin(value = "0.01", message = "O desconto deve ser maior que zero.")
    @Digits(integer = 8, fraction = 2)
    @Column(name = "desconto", nullable = false, precision = 10, scale = 2)
    private BigDecimal desconto;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_desconto", nullable = false, length = 20)
    private TipoDesconto tipoDesconto;

    @NotNull
    @DecimalMin(value = "0.00")
    @Digits(integer = 8, fraction = 2)
    @Column(name = "valor_minimo_pedido", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorMinimoPedido;

    @NotNull
    @FutureOrPresent(message = "A data de validade não pode estar no passado.")
    @Column(name = "data_de_validade", nullable = false)
    private LocalDate dataDeValidade;

    @Positive(message = "O limite de usos deve ser maior que zero.")
    @Column(name = "limite_usos", nullable = false)
    private int limiteDeUsos;

    @PositiveOrZero
    @Column(name = "quantidade_de_usos", nullable = false)
    private int quantidadeDeUsos;

    @Version
    private long version;

    public Coupon(String codigo, BigDecimal desconto, TipoDesconto tipoDesconto,
                  BigDecimal valorMinimoPedido, LocalDate dataDeValidade, int limiteDeUsos) {
        this.codigo = Objects.requireNonNull(codigo, "O código é obrigatório.")
                .trim()
                .toUpperCase(Locale.ROOT);
        this.desconto = Objects.requireNonNull(desconto, "O desconto é obrigatório.");
        this.tipoDesconto = Objects.requireNonNull(tipoDesconto, "O tipo de desconto é obrigatório.");
        this.valorMinimoPedido = Objects.requireNonNull(valorMinimoPedido, "O valor mínimo é obrigatório.");
        this.dataDeValidade = Objects.requireNonNull(dataDeValidade, "A validade é obrigatória.");
        if (this.codigo.isBlank()) {
            throw new IllegalArgumentException("O código do cupom não pode estar em branco.");
        }
        if (this.codigo.length() > 60) {
            throw new IllegalArgumentException("O código do cupom deve ter no máximo 60 caracteres.");
        }
        if (desconto.signum() <= 0) {
            throw new IllegalArgumentException("O desconto deve ser maior que zero.");
        }
        validarPrecisaoMonetaria(desconto);
        if (tipoDesconto == TipoDesconto.PERCENTUAL
                && desconto.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("O desconto percentual não pode exceder 100%.");
        }
        if (valorMinimoPedido.signum() < 0) {
            throw new IllegalArgumentException("O valor mínimo do pedido não pode ser negativo.");
        }
        validarPrecisaoMonetaria(valorMinimoPedido);
        if (limiteDeUsos <= 0) {
            throw new IllegalArgumentException("O limite de usos deve ser maior que zero.");
        }
        this.limiteDeUsos = limiteDeUsos;
        this.quantidadeDeUsos = 0;
    }

    public void validarAplicacao(BigDecimal valorPedido, LocalDate dataAtual) {
        Objects.requireNonNull(valorPedido, "O valor do pedido é obrigatório.");
        Objects.requireNonNull(dataAtual, "A data atual é obrigatória.");
        if (dataAtual.isAfter(dataDeValidade)) {
            throw new IllegalStateException("O cupom está expirado.");
        }
        if (quantidadeDeUsos >= limiteDeUsos) {
            throw new IllegalStateException("O cupom atingiu o limite de usos.");
        }
        if (valorPedido.compareTo(valorMinimoPedido) < 0) {
            throw new IllegalStateException("O pedido não atingiu o valor mínimo para este cupom.");
        }
        if (valorPedido.signum() <= 0) {
            throw new IllegalStateException("Não é possível aplicar cupom a um pedido sem valor.");
        }
    }

    public BigDecimal calcularDesconto(BigDecimal valorPedido) {
        Objects.requireNonNull(valorPedido, "O valor do pedido é obrigatório.");
        if (valorPedido.compareTo(valorMinimoPedido) < 0) {
            throw new IllegalStateException("O pedido não atingiu o valor mínimo para este cupom.");
        }
        BigDecimal valorDesconto = switch (tipoDesconto) {
            case VALOR -> desconto;
            case PERCENTUAL -> valorPedido.multiply(desconto)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        };
        return valorDesconto.min(valorPedido);
    }

    public void registrarUso(BigDecimal valorPedido, LocalDate dataAtual) {
        validarAplicacao(valorPedido, dataAtual);
        quantidadeDeUsos++;
    }

    public void estornarUso() {
        if (quantidadeDeUsos == 0) {
            throw new IllegalStateException("Não há uso do cupom para estornar.");
        }
        quantidadeDeUsos--;
    }

    private void validarPrecisaoMonetaria(BigDecimal valor) {
        if (valor.scale() > 2 || valor.precision() - valor.scale() > 8) {
            throw new IllegalArgumentException("O valor deve ter no máximo duas casas decimais.");
        }
    }

    public void atualizarDados(String codigo, BigDecimal desconto, TipoDesconto tipoDesconto,
                               BigDecimal valorMinimoPedido, LocalDate dataDeValidade, int limiteDeUsos){
        this.codigo = codigo;
        this.desconto = desconto;
        this.tipoDesconto = tipoDesconto;
        this.valorMinimoPedido = valorMinimoPedido;
        this.dataDeValidade = dataDeValidade;
        this.limiteDeUsos = limiteDeUsos;
    }
}
