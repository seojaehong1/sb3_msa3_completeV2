package com.example.order.service;

import com.example.order.dto.OrderCreateRequest;
import com.example.order.dto.OrderItemRequest;
import com.example.order.model.Order;
import com.example.order.model.OrderItem;
import com.example.order.model.OrderStatus;
import com.example.order.repository.OrderRepository;
import com.example.order.repository.OrderItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final RestTemplate restTemplate;

    // 전체 주문 조회
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // ID로 주문 조회
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("주문을 찾을 수 없습니다. ID: " + id));
    }

    // 사용자별 주문 조회 (최신순)
    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserIdOrderByOrderDateDesc(userId);
    }

    // 상태별 주문 조회
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    // 오늘 주문 조회
    public List<Order> getTodayOrders() {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        return orderRepository.findByOrderDateAfter(startOfDay);
    }

    // 주문 생성
    @Transactional
    public Order createOrder(OrderCreateRequest request) {
        // 주문 아이템 검증
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new RuntimeException("주문 항목이 필요합니다.");
        }

        // 주문 생성
        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setCustomerName(request.getCustomerName());
        order.setCustomerEmail(request.getCustomerEmail());
        LocalDateTime orderDate = LocalDateTime.now();
        order.setOrderDate(orderDate);
        order.setMemo(request.getMemo());
        order.setStatus(OrderStatus.PENDING);
        
        // 초기 expectedCompletionTime 설정 (최소 조리 시간 5분으로 설정)
        // 아이템 추가 후 calculateTotals()에서 재계산됨
        order.setExpectedCompletionTime(orderDate.plusMinutes(5));

        // 주문 아이템 추가 및 검증
        for (OrderItemRequest itemRequest : request.getItems()) {
            // 필수 필드 검증
            if (itemRequest.getMenuId() == null) {
                throw new RuntimeException("메뉴 ID가 필요합니다.");
            }
            if (itemRequest.getMenuName() == null || itemRequest.getMenuName().trim().isEmpty()) {
                throw new RuntimeException("메뉴 이름이 필요합니다.");
            }
            if (itemRequest.getPrice() == null || itemRequest.getPrice() <= 0) {
                throw new RuntimeException("유효한 가격이 필요합니다.");
            }
            if (itemRequest.getQuantity() == null || itemRequest.getQuantity() <= 0) {
                throw new RuntimeException("유효한 수량이 필요합니다.");
            }
            if (itemRequest.getPreparationTime() == null || itemRequest.getPreparationTime() < 0) {
                throw new RuntimeException("유효한 조리 시간이 필요합니다.");
            }

            // Product Service에서 메뉴 정보 조회 (실제로는 Feign Client 사용 권장)
            // 여기서는 간단히 직접 값을 사용
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setMenuId(itemRequest.getMenuId());
            item.setMenuName(itemRequest.getMenuName());
            item.setMenuCode(itemRequest.getMenuCode());
            item.setPrice(itemRequest.getPrice());
            item.setQuantity(itemRequest.getQuantity());
            item.setPreparationTime(itemRequest.getPreparationTime());
            item.setTemperature(itemRequest.getTemperature());
            item.setOptions(itemRequest.getOptions());

            // addOrderItem은 자동으로 calculateTotals()를 호출하여 expectedCompletionTime을 설정합니다
            order.addOrderItem(item);
        }

        // 총액 및 예상 완료 시간 계산 (아이템이 없는 경우를 대비해 한 번 더 호출)
        order.calculateTotals();

        // 모든 데이터가 설정된 후 한 번에 저장 (cascade로 OrderItem도 함께 저장됨)
        return orderRepository.save(order);
    }

    // 주문 상태 변경
    @Transactional
    public Order updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = getOrderById(orderId);

        // 상태 전환 가능 여부 체크
        if (!order.getStatus().canTransitionTo(newStatus)) {
            throw new RuntimeException(
                    "주문 상태를 변경할 수 없습니다. 현재: " + order.getStatus() + ", 요청: " + newStatus
            );
        }

        order.updateStatus(newStatus);
        return orderRepository.save(order);
    }

    // 주문 취소
    @Transactional
    public Order cancelOrder(Long orderId) {
        Order order = getOrderById(orderId);

        // 완료된 주문은 취소 불가
        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new RuntimeException("완료된 주문은 취소할 수 없습니다.");
        }

        order.updateStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }

    // 준비 중인 주문 조회 (조리 중 + 준비 완료)
    public List<Order> getActiveOrders() {
        List<Order> preparing = orderRepository.findByStatus(OrderStatus.PREPARING);
        List<Order> ready = orderRepository.findByStatus(OrderStatus.READY);
        preparing.addAll(ready);
        return preparing;
    }

    // 주문 삭제 (관리자용)
    @Transactional
    public void deleteOrder(Long orderId) {
        Order order = getOrderById(orderId);
        orderRepository.delete(order);
    }
}