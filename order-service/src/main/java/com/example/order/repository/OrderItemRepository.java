package com.example.order.repository;

import com.example.order.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // 특정 주문의 아이템 조회
    List<OrderItem> findByOrderId(Long orderId);

    // 특정 메뉴의 주문 내역 조회
    List<OrderItem> findByMenuId(Long menuId);
}
