package com.example.order.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ORDERS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;  // 주문한 회원 ID
    
    @Column(name = "customer_name", nullable = false)
    private String customerName;  // 주문자 이름
    
    @Column(name = "customer_email", nullable = false)
    private String customerEmail;  // 주문자 이메일
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();
    
    @Column(name = "total_price", nullable = false)
    private Integer totalPrice = 0;  // 총 주문 금액
    
    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;  // 주문 시각
    
    @Column(name = "expected_completion_time", nullable = false)
    private LocalDateTime expectedCompletionTime;  // 예상 완료 시각
    
    @Column(name = "total_preparation_time", nullable = false)
    private Integer totalPreparationTime = 0;  // 총 조리 시간 (분)
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status = OrderStatus.PENDING;  // 주문 상태
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;  // 완료 시각
    
    @Column(length = 500)
    private String memo;  // 요청사항
    
    // 주문 아이템 추가 메서드
    public void addOrderItem(OrderItem item) {
        orderItems.add(item);
        item.setOrder(this);
        calculateTotals();
    }
    
    // 총액 및 조리시간 계산
    public void calculateTotals() {
        this.totalPrice = orderItems.stream()
            .mapToInt(item -> item.getPrice() * item.getQuantity())
            .sum();
        
        this.totalPreparationTime = orderItems.stream()
            .mapToInt(item -> item.getPreparationTime())
            .max()
            .orElse(5);  // 가장 긴 조리시간 기준
        
        // expectedCompletionTime은 항상 설정되어야 함 (nullable = false)
        if (this.orderDate != null) {
            this.expectedCompletionTime = this.orderDate.plusMinutes(this.totalPreparationTime);
        } else {
            // orderDate가 null인 경우를 대비해 현재 시간 기준으로 설정
            this.expectedCompletionTime = LocalDateTime.now().plusMinutes(this.totalPreparationTime);
        }
    }
    
    // 주문 상태 변경
    public void updateStatus(OrderStatus newStatus) {
        this.status = newStatus;
        if (newStatus == OrderStatus.COMPLETED) {
            this.completedAt = LocalDateTime.now();
        }
    }
}
