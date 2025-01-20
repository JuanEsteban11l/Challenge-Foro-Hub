package com.aluracursos.forohub.api.repository;

import com.aluracursos.forohub.api.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;

public interface UserRepository extends JpaRepository<User, Long > {
    UserDetails findByLogin(String username);
}
