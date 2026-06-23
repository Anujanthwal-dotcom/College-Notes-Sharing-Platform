package com.notesbuddy.repository;

import com.notesbuddy.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UserRepository extends JpaRepository<User, Long> {
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.college LEFT JOIN FETCH u.course WHERE u.email = :email")
    Optional<User> findByEmailWithDetails(String email);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
