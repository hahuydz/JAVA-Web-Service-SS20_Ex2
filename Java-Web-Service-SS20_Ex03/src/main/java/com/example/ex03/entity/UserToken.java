package com.example.ex03.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_tokens")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 1000)
    private String accessToken;

    @Column(nullable = false, unique = true, length = 1000)
    private String refreshToken;

    @Column(nullable = false)
    private boolean isRevoked;

    @Column(nullable = false)
    private boolean isExpired;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;
}