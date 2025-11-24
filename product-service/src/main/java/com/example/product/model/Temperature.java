package com.example.product.model;

public enum Temperature {
    HOT("따뜻한"),
    ICED("차가운"),
    BOTH("선택가능");
    
    private final String displayName;
    
    Temperature(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}
