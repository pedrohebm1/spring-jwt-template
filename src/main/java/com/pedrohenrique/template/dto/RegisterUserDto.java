package com.pedrohenrique.template.dto;

import lombok.Builder;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Builder
public record RegisterUserDto(

    @NotBlank(message = "The username is required.")
    @Size(min = 3, max = 30, message = "O nome de usuário deve ter entre 3 e 30 caracteres.")
    @Pattern(
        regexp = "^[a-zA-Z0-9_](?!.*\\.\\.)[a-zA-Z0-9_.]*[a-zA-Z0-9_]$", 
        message = "The username can only contain letters, numbers, dots, and underscores. It cannot start or end with a dot, nor contain two consecutive dots."
    )
    String username,

    @NotBlank(message = "The email is required.")
    @Email(message = "Por favor, insira um endereço de e-mail válido.")
    @Size(max = 100, message = "The email cannot exceed 100 characters.")
    String email,

    @NotBlank(message = "The password is required.")
    @Size(min = 8, max = 64, message = "A senha deve ter entre 8 e 64 caracteres.")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
        message = "The password must contain at least one uppercase letter, one lowercase letter, a number, and a special character."
    )
    String password
) {

    public RegisterUserDto {
        if (username != null) {
            username = username.trim().toLowerCase();
        }
        
        if (email != null) {
            email = email.trim().toLowerCase();
        }

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Invalid username.");
        }
    }
}