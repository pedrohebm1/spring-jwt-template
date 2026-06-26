package com.pedrohenrique.template.dto;

import lombok.Builder;

@Builder
public record LoginResponse(String token, long expiresIn) {
}
