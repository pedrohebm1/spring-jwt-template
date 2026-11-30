package com.pedrohenrique.template.service.auth;

import java.time.Instant;

import org.springframework.stereotype.Service;

import com.pedrohenrique.template.exceptions.custom.InvalidRefreshTokenException;
import com.pedrohenrique.template.model.refreshtoken.RefreshToken;
import com.pedrohenrique.template.model.user.User;
import com.pedrohenrique.template.repository.RefreshTokenRepository;

import jakarta.transaction.Transactional;

@Service
public class RefreshTokenService {

    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenService(JwtService jwtService, RefreshTokenRepository refreshTokenRepository) {
        this.jwtService = jwtService;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public RefreshToken createRefreshToken(User user) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);

        String longTermToken = jwtService.generateLongTermToken();
        refreshToken.setToken(longTermToken);

        refreshToken.setExpirationTime(Instant.now().plusMillis(jwtService.getLongTermExpirationTime()));

        return refreshTokenRepository.save(refreshToken);
    }

    @Transactional
    public void revokeToken(String token) {
        RefreshToken storedRefreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Refresh token não encontrado no banco."));

        if (!jwtService.isLongTermTokenValid(storedRefreshToken)) {
            return;
        }

        storedRefreshToken.setRevoked(true);
        refreshTokenRepository.save(storedRefreshToken);
    }

    public String refreshToken(String requestToken) {
        RefreshToken storedRefreshToken = refreshTokenRepository.findByToken(requestToken)
                .orElseThrow(() -> new InvalidRefreshTokenException("Refresh token não encontrado no banco."));

        if (!jwtService.isLongTermTokenValid(storedRefreshToken)) {
            throw new InvalidRefreshTokenException("Refresh token inválido, expirado ou revogado.");
        }

        return jwtService.generateToken(storedRefreshToken.getUser());
    }
}