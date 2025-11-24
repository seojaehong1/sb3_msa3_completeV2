package com.example.order.controller;

import com.example.order.dto.OrderCreateRequest;
import com.example.order.model.Order;
import com.example.order.model.OrderStatus;
import com.example.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 전체 주문 조회
     * GET /api/orders
     */
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    /**
     * ID로 주문 조회
     * GET /api/orders/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(orderService.getOrderById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 사용자별 주문 조회 (최신순)
     * GET /api/orders/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getOrdersByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getOrdersByUserId(userId));
    }

    /**
     * 상태별 주문 조회
     * GET /api/orders/status/{status}
     * 예: /api/orders/status/PENDING
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Order>> getOrdersByStatus(@PathVariable OrderStatus status) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status));
    }

    /**
     * 오늘 주문 조회
     * GET /api/orders/today
     */
    @GetMapping("/today")
    public ResponseEntity<List<Order>> getTodayOrders() {
        return ResponseEntity.ok(orderService.getTodayOrders());
    }

    /**
     * 준비 중인 주문 조회 (조리 중 + 준비 완료)
     * GET /api/orders/active
     */
    @GetMapping("/active")
    public ResponseEntity<List<Order>> getActiveOrders() {
        return ResponseEntity.ok(orderService.getActiveOrders());
    }

    /**
     * 주문 생성
     * POST /api/orders
     */
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody OrderCreateRequest request) {
        try {
            log.info("주문 생성 요청 받음: userId={}, items={}", 
                request != null ? request.getUserId() : null,
                request != null && request.getItems() != null ? request.getItems().size() : 0);
            
            // 요청 검증
            if (request == null) {
                log.warn("주문 정보가 null입니다.");
                return ResponseEntity.badRequest().body("주문 정보가 없습니다.");
            }
            if (request.getUserId() == null) {
                log.warn("사용자 ID가 null입니다.");
                return ResponseEntity.badRequest().body("사용자 ID가 필요합니다.");
            }
            if (request.getCustomerName() == null || request.getCustomerName().trim().isEmpty()) {
                log.warn("고객 이름이 없습니다.");
                return ResponseEntity.badRequest().body("고객 이름이 필요합니다.");
            }
            if (request.getCustomerEmail() == null || request.getCustomerEmail().trim().isEmpty()) {
                log.warn("고객 이메일이 없습니다.");
                return ResponseEntity.badRequest().body("고객 이메일이 필요합니다.");
            }
            if (request.getItems() == null || request.getItems().isEmpty()) {
                log.warn("주문 항목이 없습니다.");
                return ResponseEntity.badRequest().body("주문 항목이 필요합니다.");
            }
            
            Order created = orderService.createOrder(request);
            log.info("주문 생성 성공: orderId={}", created.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            log.error("주문 생성 중 RuntimeException 발생", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("주문 생성 중 오류가 발생했습니다: " + e.getMessage());
        } catch (Exception e) {
            log.error("주문 생성 중 예상치 못한 오류 발생", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("주문 생성 중 오류가 발생했습니다: " + e.getMessage());
        }
    }

    /**
     * 주문 상태 변경
     * PATCH /api/orders/{id}/status?status=PREPARING
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status) {
        try {
            Order updated = orderService.updateOrderStatus(id, status);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 주문 취소
     * DELETE /api/orders/{id}/cancel
     */
    @DeleteMapping("/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable Long id) {
        try {
            Order cancelled = orderService.cancelOrder(id);
            return ResponseEntity.ok(cancelled);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 주문 삭제 (관리자용)
     * DELETE /api/orders/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        try {
            orderService.deleteOrder(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
