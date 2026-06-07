package com.example.ex03.service;

import com.example.ex03.entity.AppUser;
import com.example.ex03.entity.UserToken;
import com.example.ex03.repository.AppUserRepository;
import com.example.ex03.repository.UserTokenRepository;
import com.example.ex03.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository userRepository;
    private final UserTokenRepository tokenRepository;
    private final JwtService jwtService;

    public Map<String, String> login(String username, String password) {
        AppUser user = userRepository.findByUsername(username)
                .filter(u -> u.getPassword().equals(password))
                .orElseThrow(() -> new RuntimeException("Sai thông tin đăng nhập"));

        String access = jwtService.generateAccessToken(user);
        String refresh = jwtService.generateRefreshToken(user);

        tokenRepository.save(UserToken.builder()
                .user(user).accessToken(access).refreshToken(refresh)
                .isRevoked(false).isExpired(false).build());

        return Map.of("accessToken", access, "refreshToken", refresh);
    }

    public Map<String, String> refresh(String refreshToken) {
        UserToken tokenEntity = tokenRepository.findByRefreshToken(refreshToken)
                .filter(t -> !t.isRevoked() && !t.isExpired())
                .orElseThrow(() -> new RuntimeException("Token bị từ chối"));

        String newAccess = jwtService.generateAccessToken(tokenEntity.getUser());
        tokenEntity.setAccessToken(newAccess); // Cập nhật Access Token mới vào session
        tokenRepository.save(tokenEntity);

        return Map.of("accessToken", newAccess);
    }

    public void logout(String username) {
        AppUser user = userRepository.findByUsername(username).orElseThrow();
        List<UserToken> activeTokens = tokenRepository.findAllActiveTokensByUser(user.getId());

        // Dùng Stream lặp để đánh dấu Revoke
        activeTokens.stream().forEach(t -> {
            t.setRevoked(true);
            t.setExpired(true);
        });
        tokenRepository.saveAll(activeTokens);
    }
}