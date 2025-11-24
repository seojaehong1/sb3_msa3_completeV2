package com.example.order.dto;

import lombok.Data;
import java.util.List;


@Data
public class OrderCreateRequest {
    private Long userId;
    private String customerName;
    private String customerEmail;
    private String memo;
    private List<OrderItemRequest> items;
}