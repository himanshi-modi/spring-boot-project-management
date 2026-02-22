package com.app.SpringbootApplication.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.app.SpringbootApplication.domain.model.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);


    boolean existsByEmail(String email);
}
