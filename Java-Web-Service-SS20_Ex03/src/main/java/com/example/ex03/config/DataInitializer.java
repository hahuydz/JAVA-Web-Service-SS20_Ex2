package com.example.ex03.config;

import com.example.ex03.entity.*;
import com.example.ex03.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository userRepository;
    private final ProductRepository productRepository;
    private final PurchaseOrderRepository orderRepository;

    @Override
    public void run(String... args) throws Exception {
        // Tạo User
        AppUser user = new AppUser(null, "johndoe", "123456", "john@gmail.com");
        userRepository.save(user);

        // Tạo Sản phẩm
        Product p1 = Product.builder().name("Laptop Dell").price(1000.0).build();
        Product p2 = Product.builder().name("Chuột Logitech").price(50.0).build();
        productRepository.saveAll(List.of(p1, p2));

        // Tạo Đơn hàng COMPLETED
        PurchaseOrder order1 = PurchaseOrder.builder().user(user).orderDate(LocalDateTime.now()).status(OrderStatus.COMPLETED).build();
        OrderItem item1 = OrderItem.builder().order(order1).product(p1).quantity(1).unitPrice(1000.0).build();
        OrderItem item2 = OrderItem.builder().order(order1).product(p2).quantity(2).unitPrice(50.0).build();
        order1.setOrderItems(List.of(item1, item2));
        orderRepository.save(order1);

        // Tạo Đơn hàng PENDING (Cái này sẽ bị Stream API filter loại bỏ)
        PurchaseOrder order2 = PurchaseOrder.builder().user(user).orderDate(LocalDateTime.now()).status(OrderStatus.PENDING).build();
        OrderItem item3 = OrderItem.builder().order(order2).product(p1).quantity(5).unitPrice(1000.0).build();
        order2.setOrderItems(List.of(item3));
        orderRepository.save(order2);
    }
}