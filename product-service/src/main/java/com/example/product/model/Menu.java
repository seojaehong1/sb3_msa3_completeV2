package com.example.product.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "MENU")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Menu {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false, length = 20)
    private String menuCode;  // cof-001, ade-001, T-001
    
    @Column(nullable = false, length = 100)
    private String name;  // 메뉴명
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MenuCategory category;  // COFFEE, ADE, TEA
    
    @Column(nullable = false)
    private Integer price;  // 기본 판매가
    
    @Column(length = 50)
    private String capacity;  // 기본 용량 (L 710ml, XL 960ml)
    
    @Column(columnDefinition = "TEXT")
    private String allergyInfo;  // 알레르기 정보
    
    @Column(columnDefinition = "TEXT")
    private String description;  // 설명
    
    @Column(nullable = false)
    private Integer stock = 100;  // 재고 (기본값 100)
    
    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Temperature temperature;  // HOT, ICED, BOTH
    
    @Column(nullable = false)
    private Boolean available = true;  // 판매 가능 여부
    
    @Column(nullable = false)
    private Integer preparationTime = 5;  // 조리 시간 (분) - 기본값 5분
}
