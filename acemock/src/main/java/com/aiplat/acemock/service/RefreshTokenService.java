package com.aiplat.acemock.service;

import com.aiplat.acemock.entity.RefreshToken;
import com.aiplat.acemock.entity.UserEntity;
import com.aiplat.acemock.repository.RefreshTokenRepository;
import com.aiplat.acemock.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.UUID;

@Service
@Transactional
public class RefreshTokenService {

    private RefreshTokenRepository refreshTokenRepository;
    private UserRepository userRepository;
    private final long REFRESH_TOKEN_DURATION = 1000 * 60 * 60 * 24 * 7;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, UserRepository userRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
    }
    public RefreshToken createRefreshToken(String email){
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        refreshTokenRepository.deleteByUserEntity(user);
        refreshTokenRepository.flush(); // <-- force DELETE to execute now

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserEntity(user);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpieryDate(
                new Date(System.currentTimeMillis() + REFRESH_TOKEN_DURATION)
        );
        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken verifyRefreshToken(String token){
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(()-> new RuntimeException("Refresh token not found"));
        if (refreshToken.getExpieryDate().before(new Date())){
            refreshTokenRepository.delete(refreshToken);
            throw new RuntimeException("Refresh token expired");
        }
        return refreshToken;
    }
    public void deleteByUser(String email){
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(()-> new RuntimeException("User not found"));
        refreshTokenRepository.deleteByUserEntity(user);
    }
}

