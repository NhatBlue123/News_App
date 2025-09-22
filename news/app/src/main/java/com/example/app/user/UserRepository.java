package com.example.app.user;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

//khoa chinh user id: String
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByUsername(String username);
}
