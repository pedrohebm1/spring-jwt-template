package com.pedrohenrique.template.dto;

import lombok.Builder;

@Builder 
public record RefreshTokenResponse(String token, long expiresIn) {
    
}
