package com.api.apigestorpedidos.Repositories;

import com.api.apigestorpedidos.Domain.Order.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
}
