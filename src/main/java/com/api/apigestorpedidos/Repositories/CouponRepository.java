package com.api.apigestorpedidos.Repositories;

import com.api.apigestorpedidos.Domain.Coupon.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {
}
