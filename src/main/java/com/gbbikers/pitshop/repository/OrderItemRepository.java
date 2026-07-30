package com.gbbikers.pitshop.repository;

import com.gbbikers.pitshop.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
