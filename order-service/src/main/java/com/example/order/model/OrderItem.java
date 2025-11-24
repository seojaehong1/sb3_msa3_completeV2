package com.example.order.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "ORDER_ITEMS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    @JsonIgnore  // JSON 직렬화 시 순환 참조 방지
    private Order order;
    
    @Column(name = "menu_id", nullable = false)
    private Long menuId;  // 메뉴 ID
    
    @Column(name = "menu_name", nullable = false, length = 100)
    private String menuName;  // 메뉴명
    
    @Column(name = "menu_code", length = 20)
    private String menuCode;  // 메뉴 코드
    
    @Column(nullable = false)
    private Integer price;  // 개당 가격
    
    @Column(nullable = false)
    private Integer quantity;  // 수량
    
    @Column(name = "preparation_time", nullable = false)
    private Integer preparationTime;  // 조리 시간 (분)
    
    @Column(length = 10)
    private String temperature;  // HOT or ICED
    
    @Column(length = 200)
    private String options;  // 추가 옵션 (샷 추가, 시럽 추가 등)
    
    // 소계 계산
    public Integer getSubtotal() {
        return this.price * this.quantity;
    }
}
