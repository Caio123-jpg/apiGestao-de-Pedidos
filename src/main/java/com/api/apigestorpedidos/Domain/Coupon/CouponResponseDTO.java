package com.api.apigestorpedidos.Domain.Coupon;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CouponResponseDTO(
        Long id,
        String codigo,
        BigDecimal desconto,
        TipoDesconto tipoDesconto,
        BigDecimal valorMinimoPedido,
        LocalDate dataDeValidade,
        int limiteDeUsos,
        int quantidadeDeUsos
) {
    public CouponResponseDTO(Coupon coupon){
        this(
                coupon.getId(),
                coupon.getCodigo(),
                coupon.getDesconto(),
                coupon.getTipoDesconto(),
                coupon.getValorMinimoPedido(),
                coupon.getDataDeValidade(),
                coupon.getLimiteDeUsos(),
                coupon.getQuantidadeDeUsos()
        );
    }
}
