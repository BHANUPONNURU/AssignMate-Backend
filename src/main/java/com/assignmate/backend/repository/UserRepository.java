package com.assignmate.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.assignmate.backend.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
  Optional<User> findByUserId(String userId);
  Optional<User> findByEmail(String email);
}
