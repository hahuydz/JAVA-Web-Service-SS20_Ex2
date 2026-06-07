package com.example.ex03.controller;

import com.example.ex03.service.AuthService;
import com.example.ex03.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final AuthService authService;
    private final OrderService orderService;

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestParam String username, @RequestParam String password) {
        return ResponseEntity.ok(authService.login(username, password));
    }

    @PostMapping("/auth/refresh")
    public ResponseEntity<?> refresh(@RequestParam String refreshToken) {
        return ResponseEntity.ok(authService.refresh(refreshToken));
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<?> logout(Authentication auth) {
        authService.logout(auth.getName());
        return ResponseEntity.ok("Đã đăng xuất & vô hiệu hoá Token.");
    }

    @GetMapping("/orders/my-summary")
    public ResponseEntity<?> getMySummary() {
        return ResponseEntity.ok(orderService.getMySummary());
    }
}