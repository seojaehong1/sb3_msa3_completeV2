package com.example.order.repository;

import com.example.order.model.Order;
import com.example.order.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // 사용자별 주문 조회
    List<Order> findByUserId(Long userId);

    // 사용자별 주문 조회 (최신순)
    List<Order> findByUserIdOrderByOrderDateDesc(Long userId);

    // 주문 상태별 조회
    List<Order> findByStatus(OrderStatus status);

    // 특정 기간 주문 조회
    List<Order> findByOrderDateBetween(LocalDateTime start, LocalDateTime end);

    // 사용자별 특정 상태 주문 조회
    List<Order> findByUserIdAndStatus(Long userId, OrderStatus status);

    // 오늘 주문 조회
    List<Order> findByOrderDateAfter(LocalDateTime date);
}
