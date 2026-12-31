package com.api.apigestorpedidos.Services;

import com.api.apigestorpedidos.Domain.Coupon.Coupon;
import com.api.apigestorpedidos.Domain.Coupon.CouponRequestDTO;
import com.api.apigestorpedidos.Domain.Coupon.CouponResponseDTO;
import com.api.apigestorpedidos.Repositories.CouponRepository;
import com.api.apigestorpedidos.Repositories.OrderRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final OrderRepository orderRepository;


    @Transactional
    public CouponResponseDTO cadastrarCupom(CouponRequestDTO dto) {
        Coupon coupon = new Coupon(
                dto.codigo(),
                dto.desconto(),
                dto.tipoDesconto(),
                dto.valorMinimoPedido(),
                dto.dataDeValidade(),
                dto.limiteDeUsos()
        );

        Coupon salvo = couponRepository.save(coupon);
        return new CouponResponseDTO(salvo);
    }

    @Transactional
    public List<CouponResponseDTO> listarCupoms() {

        return couponRepository.findAll()
                .stream()
                .map(CouponResponseDTO::new)
                .toList();
    }

    @Transactional
    public CouponResponseDTO atualizarCupom(Long id, CouponRequestDTO dto) {
        Coupon coupon = buscarCupomPorId(id);

        coupon.atualizarDados(
                dto.codigo(),
                dto.desconto(),
                dto.tipoDesconto(),
                dto.valorMinimoPedido(),
                dto.dataDeValidade(),
                dto.limiteDeUsos()
        );

        return new CouponResponseDTO(coupon);
    }

    @Transactional
    public void excluirCupom(Long id) {
        Coupon coupon = buscarCupomPorId(id);

        if (orderRepository.existsById(id)){
            throw new IllegalStateException("Não é possível excluir um cupom que possui um pedido registrado!");
        }

        couponRepository.delete(coupon);
    }

    @Transactional
    public CouponResponseDTO buscarPorId(Long id){
        Coupon coupon = buscarCupomPorId(id);

        return new CouponResponseDTO(coupon);
    }


    private Coupon buscarCupomPorId(Long id) {
        return couponRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cupom não encontrado")
                );
    }
}
