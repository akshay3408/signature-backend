package com.akshay.signatureapp.repository; 

import java.util.Optional;
import com.akshay.signatureapp.model.RefreshToken;
import com.akshay.signatureapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> { 
    Optional<RefreshToken> findByToken(String token);

    void deleteByUser(User user);
} 