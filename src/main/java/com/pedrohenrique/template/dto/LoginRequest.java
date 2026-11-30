package com.pedrohenrique.template.dto;
import lombok.Builder;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Builder
public record LoginRequest(

    @NotBlank(message = "The email is required.")
    @Email(message = "Por favor, insira um endereço de e-mail válido.")
    String email,

    @NotBlank(message = "The password is required.")
    String password
) {

    // Construtor compacto para higienização e segurança de dados idêntico ao de registro
    public LoginRequest {
        if (email != null) {
            // Garante que o email seja transformado em minúsculas antes de tentar autenticar no banco
            email = email.trim().toLowerCase();
        }
    }
}
