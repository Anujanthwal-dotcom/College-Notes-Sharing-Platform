package com.notesbuddy.service;

import com.notesbuddy.entity.SearchLog;
import com.notesbuddy.entity.User;
import com.notesbuddy.repository.SearchLogRepository;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SearchService {

    private final SearchLogRepository searchLogRepository;

    public void logSearch(User user, String searchTerm) {
        String term = searchTerm.trim().toLowerCase();
        if (term.isEmpty()) return;

        try {
            SearchLog existing = searchLogRepository.findByQueryAndUserId(term, user.getId())
                    .orElse(null);

            if (existing != null) {
                existing.setTimestamp(java.time.Instant.now());
                searchLogRepository.save(existing);
            } else {
                SearchLog searchLog = new SearchLog();
                searchLog.setQuery(term);
                searchLog.setUser(user);
                searchLogRepository.save(searchLog);
            }
        } catch (Exception e) {
            log.error("Failed to log search for user {}", user.getId(), e);
        }
    }

    public List<String> getRecentSearches(User user) {
        return searchLogRepository.findByUserIdOrderByTimestampDesc(user.getId())
                .stream()
                .map(SearchLog::getQuery)
                .limit(5)
                .collect(Collectors.toList());
    }
}
