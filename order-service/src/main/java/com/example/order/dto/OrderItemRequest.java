package com.example.order.dto;

import lombok.Data;

@Data
public class OrderItemRequest {
    private Long menuId;
    private String menuName;
    private String menuCode;
    private Integer price;
    private Integer quantity;
    private Integer preparationTime;
    private String temperature;
    private String options;
}