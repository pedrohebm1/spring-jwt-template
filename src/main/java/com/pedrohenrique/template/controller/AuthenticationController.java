package com.pedrohenrique.template.controller;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pedrohenrique.template.dto.AuthResponse;
import com.pedrohenrique.template.dto.LoginRequest;
import com.pedrohenrique.template.dto.RefreshTokenRequest;
import com.pedrohenrique.template.dto.RefreshTokenResponse;
import com.pedrohenrique.template.dto.RegisterUserDto;
import com.pedrohenrique.template.model.refreshtoken.RefreshToken;
import com.pedrohenrique.template.model.user.User;
import com.pedrohenrique.template.service.auth.AuthenticationService;
import com.pedrohenrique.template.service.auth.JwtService;
import com.pedrohenrique.template.service.auth.RefreshTokenService;

@RequestMapping("/auth")
@RestController
public class AuthenticationController {

    private final JwtService jwtService;
    private final AuthenticationService authenticationService;
    private final RefreshTokenService refreshTokenService;

    public AuthenticationController(JwtService jwtService, AuthenticationService authenticationService,
            RefreshTokenService refreshTokenService) {
        this.jwtService = jwtService;
        this.authenticationService = authenticationService;
        this.refreshTokenService = refreshTokenService;
    }

    private AuthResponse generateResponse(String accessToken, String refreshToken) {
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .accessTokenExpiresIn(jwtService.getExpirationTime())
                .refreshTokenExpiresIn(jwtService.getLongTermExpirationTime())
                .build();
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Validated @RequestBody RegisterUserDto registerUserDto) {
        User registeredUser = authenticationService.signup(registerUserDto);

        RefreshToken refreshToken = refreshTokenService.createRefreshToken(registeredUser);
        String jwtToken = jwtService.generateToken(registeredUser);
        return ResponseEntity.ok(generateResponse(jwtToken, refreshToken.getToken()));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> authenticate(@Validated @RequestBody LoginRequest loginUserDto) {
        User authenticatedUser = authenticationService.authenticate(loginUserDto);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(authenticatedUser);
        String jwtToken = jwtService.generateToken(authenticatedUser);

        return ResponseEntity.ok(generateResponse(jwtToken, refreshToken.getToken()));
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<RefreshTokenResponse> refreshToken(@Validated @RequestBody RefreshTokenRequest refreshTokenRequest) {
        String accessToken = refreshTokenService.refreshToken(refreshTokenRequest.refreshToken());
        RefreshTokenResponse response = RefreshTokenResponse.builder()
            .token(accessToken)
            .expiresIn(jwtService.getExpirationTime())
            .build();

        return ResponseEntity.ok(response);
    }
}