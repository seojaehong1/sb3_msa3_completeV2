package com.example.product.model;


public enum MenuCategory {
    COFFEE("커피"),
    LATTE("라떼"),
    ADE("에이드"),
    TEA("티");
    
    private final String displayName;
    
    MenuCategory(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}
