package com.notesbuddy.controller;

import com.notesbuddy.dto.request.SearchNotesRequest;
import com.notesbuddy.dto.response.SearchResponse;
import com.notesbuddy.entity.Note;
import com.notesbuddy.security.CustomUserDetails;
import com.notesbuddy.service.NoteService;
import com.notesbuddy.service.SearchService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;
    private final NoteService noteService;

    @GetMapping
    public ResponseEntity<SearchResponse<Note>> executeSearch(
            @ModelAttribute SearchNotesRequest queryDto,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        if (queryDto.getSearchTerm() != null && userDetails != null) {
            searchService.logSearch(userDetails.getUser(), queryDto.getSearchTerm());
        }
        return ResponseEntity.ok(noteService.searchNotes(queryDto));
    }

    @GetMapping("/history")
    public ResponseEntity<List<String>> getSearchHistory(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(searchService.getRecentSearches(userDetails.getUser()));
    }
}
