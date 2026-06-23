package com.notesbuddy.service;

import com.notesbuddy.dto.response.AnalyticsResponse;
import com.notesbuddy.dto.response.MessageResponse;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserService userService;
    private final NoteService noteService;
    private final StorageService storageService;
    private final EntityManager entityManager;

    public AnalyticsResponse getAnalytics() {
        return new AnalyticsResponse(userService.getUserCount(), noteService.getNotesCount());
    }

    @Transactional
    public MessageResponse resetApplication() {
        log.warn("Application reset initiated!");
        try {
            storageService.emptyBucket();
            entityManager.createNativeQuery(
                    "TRUNCATE TABLE notes, users, colleges, course RESTART IDENTITY CASCADE")
                    .executeUpdate();
            log.info("Application reset successful.");
            return new MessageResponse("Application data and storage have been completely reset.");
        } catch (Exception e) {
            log.error("CRITICAL: Application reset failed mid-process", e);
            throw new RuntimeException("Failed to complete application reset. " +
                    "System may be in unstable state.");
        }
    }
}
