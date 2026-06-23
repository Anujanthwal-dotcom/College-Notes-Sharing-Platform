package com.notesbuddy.service;

import com.notesbuddy.dto.response.AnalyticsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final UserService userService;
    private final NoteService noteService;

    public AnalyticsResponse get() {
        return new AnalyticsResponse(userService.getUserCount(), noteService.getNotesCount());
    }
}
