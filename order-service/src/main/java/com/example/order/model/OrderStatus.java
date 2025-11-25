package com.example.order.model;

public enum OrderStatus {
    PENDING("주문 접수"),          // 주문 접수됨
    CONFIRMED("주문 확인"),        // 주문 확인됨
    PREPARING("조리 중"),          // 조리 중
    READY("준비 완료"),            // 픽업 대기
    COMPLETED("완료"),             // 픽업 완료
    CANCELLED("취소");             // 주문 취소
    
    private final String displayName;
    
    OrderStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    // 다음 상태로 진행 가능한지 체크
    public boolean canTransitionTo(OrderStatus nextStatus) {
        return switch (this) {
            case PENDING -> nextStatus == CONFIRMED || nextStatus == PREPARING || nextStatus == CANCELLED;
            case CONFIRMED -> nextStatus == PREPARING || nextStatus == CANCELLED;
            case PREPARING -> nextStatus == READY || nextStatus == CANCELLED;
            case READY -> nextStatus == COMPLETED;
            case COMPLETED, CANCELLED -> false;
        };
    }
}
