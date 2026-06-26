package com.pedrohenrique.template.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pedrohenrique.template.model.user.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
}
