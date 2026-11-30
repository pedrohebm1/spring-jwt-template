package com.pedrohenrique.template.dto;

import lombok.Builder;

@Builder 
public record AuthResponse(
    String accessToken, 
    long accessTokenExpiresIn, 
    String refreshToken, 
    long refreshTokenExpiresIn
) {}