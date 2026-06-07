package com.example.ex03.service;

import com.example.ex03.dto.OrderSummaryDTO;
import com.example.ex03.entity.AppUser;
import com.example.ex03.entity.OrderStatus;
import com.example.ex03.entity.PurchaseOrder;
import com.example.ex03.repository.AppUserRepository;
import com.example.ex03.repository.PurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final PurchaseOrderRepository orderRepository;
    private final AppUserRepository userRepository;

    public OrderSummaryDTO getMySummary() {
        // 1. Định danh User hiện tại
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        AppUser user = userRepository.findByUsername(username).orElseThrow();

        // 2. Truy xuất thô toàn bộ đơn hàng của User
        List<PurchaseOrder> allOrders = orderRepository.findAllByUserId(user.getId());

        // 3. Xử lý logic bằng Stream API (Tuyệt đối không dùng Array hay vòng lặp)

        // BƯỚC 3.1: Lọc đơn hàng COMPLETED
        List<PurchaseOrder> completedOrders = allOrders.stream()
                .filter(order -> order.getStatus() == OrderStatus.COMPLETED)
                .collect(Collectors.toList());

        // BƯỚC 3.2: Tính tổng chi tiêu
        double totalSpent = completedOrders.stream()
                .flatMap(order -> order.getOrderItems().stream())
                .mapToDouble(item -> item.getQuantity() * item.getUnitPrice())
                .sum();

        // BƯỚC 3.3: Lấy danh sách tên sản phẩm không trùng lặp
        List<String> purchasedItems = completedOrders.stream()
                .flatMap(order -> order.getOrderItems().stream())
                .map(item -> item.getProduct().getName())
                .distinct()
                .collect(Collectors.toList());

        // 4. Trả về kết quả
        return OrderSummaryDTO.builder()
                .totalSpent(totalSpent)
                .purchasedItems(purchasedItems)
                .build();
    }
}