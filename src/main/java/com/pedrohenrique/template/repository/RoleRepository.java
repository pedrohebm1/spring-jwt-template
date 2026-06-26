package com.pedrohenrique.template.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pedrohenrique.template.model.user.role.Role;
import com.pedrohenrique.template.model.user.role.RoleName;

public interface RoleRepository extends JpaRepository<Role, Integer> {
    Optional<Role> findByName(RoleName name);
}
