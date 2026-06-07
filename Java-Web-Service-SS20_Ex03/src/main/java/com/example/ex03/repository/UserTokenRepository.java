package com.example.ex03.repository;

import com.example.ex03.entity.UserToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface UserTokenRepository extends JpaRepository<UserToken, Long> {
    Optional<UserToken> findByAccessToken(String accessToken);
    Optional<UserToken> findByRefreshToken(String refreshToken);

    @Query("SELECT t FROM UserToken t WHERE t.user.id = :userId AND t.isRevoked = false")
    List<UserToken> findAllActiveTokensByUser(@Param("userId") Long userId);
}