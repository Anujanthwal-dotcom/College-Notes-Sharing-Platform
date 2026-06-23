package com.notesbuddy.repository;

import com.notesbuddy.entity.College;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CollegeRepository extends JpaRepository<College, Long> {
    Optional<College> findByCollegeNameIgnoreCase(String collegeName);
}
