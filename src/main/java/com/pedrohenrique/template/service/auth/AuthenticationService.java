package com.pedrohenrique.template.service.auth;

import java.util.List;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.pedrohenrique.template.dto.LoginRequest;
import com.pedrohenrique.template.dto.RegisterUserDto;
import com.pedrohenrique.template.exceptions.custom.EmailAlreadyExistsException;
import com.pedrohenrique.template.exceptions.custom.UsernameAlreadyExistsException;
import com.pedrohenrique.template.model.user.User;
import com.pedrohenrique.template.model.user.role.Role;
import com.pedrohenrique.template.model.user.role.RoleName;
import com.pedrohenrique.template.repository.RoleRepository;
import com.pedrohenrique.template.repository.UserRepository;

@Service
public class AuthenticationService {
    private final UserRepository userRepository;
    
    private final PasswordEncoder passwordEncoder;

    private final RoleRepository roleRepository;
    
    private final AuthenticationManager authenticationManager;

    public AuthenticationService(
        UserRepository userRepository,
        AuthenticationManager authenticationManager,
        PasswordEncoder passwordEncoder,
        RoleRepository roleRepository
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;   
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
    }

    public User signup(RegisterUserDto input) {
    Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
        .orElseThrow(() -> new IllegalStateException("ROLE_USER não encontrada"));

    if (userRepository.findByEmail(input.email()).isPresent()) {
        throw new EmailAlreadyExistsException();
    }
    
    if (userRepository.findByUsername(input.username()).isPresent()) {
        throw new UsernameAlreadyExistsException();
    }
    
    User user = User.builder()
        .username(input.username())
        .email(input.email())
        .password(passwordEncoder.encode(input.password()))
        .role(List.of(userRole))
        .build();

    return userRepository.save(user);
}

    public User authenticate(LoginRequest input) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        input.email(),
                        input.password()
                )
        );

        return userRepository.findByEmail(input.email().toString())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
