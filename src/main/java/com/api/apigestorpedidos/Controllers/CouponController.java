package com.api.apigestorpedidos.Controllers;

import com.api.apigestorpedidos.Domain.Coupon.CouponRequestDTO;
import com.api.apigestorpedidos.Domain.Coupon.CouponResponseDTO;
import com.api.apigestorpedidos.Services.CouponService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CouponResponseDTO registrarCupom(@RequestBody @Valid CouponRequestDTO dto){
        return couponService.cadastrarCupom(dto);
    }

    @GetMapping
    public List<CouponResponseDTO> listarCupons(){
        return couponService.listarCupoms();
    }

    @PutMapping("/{id}")
    public CouponResponseDTO atualizarCupom(@PathVariable Long id, @RequestBody @Valid CouponRequestDTO dto){
        return couponService.atualizarCupom(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletarCupom(@PathVariable Long id){
        couponService.excluirCupom(id);
    }
}
