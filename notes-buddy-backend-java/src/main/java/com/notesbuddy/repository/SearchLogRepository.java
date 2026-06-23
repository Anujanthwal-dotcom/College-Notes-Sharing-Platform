package com.notesbuddy.repository;

import com.notesbuddy.entity.SearchLog;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SearchLogRepository extends JpaRepository<SearchLog, Long> {
    List<SearchLog> findByUserIdOrderByTimestampDesc(Long userId);

    Optional<SearchLog> findByQueryAndUserId(String query, Long userId);
}
