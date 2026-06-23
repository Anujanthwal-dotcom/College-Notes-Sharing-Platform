package com.notesbuddy.controller;

import com.notesbuddy.dto.request.NoteUpdateRequest;
import com.notesbuddy.dto.response.MessageResponse;
import com.notesbuddy.dto.response.SearchResponse;
import com.notesbuddy.entity.Note;
import com.notesbuddy.security.CustomUserDetails;
import com.notesbuddy.service.NoteService;
import java.io.InputStream;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/note")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    @PostMapping("/upload")
    public ResponseEntity<Note> uploadNotes(
            @RequestParam("file") MultipartFile file,
            @RequestParam("semester") Integer semester,
            @RequestParam("topic") String topic,
            @RequestParam("subject") String subject,
            @RequestParam("session") String session,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Note note = noteService.uploadFile(file, semester, topic, subject, session,
                userDetails.getUser());
        return ResponseEntity.ok(note);
    }

    @GetMapping("/my-notes")
    public ResponseEntity<java.util.List<Note>> getUserNotes(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(noteService.getUserNotes(userDetails.getUser()));
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<InputStreamResource> downloadNote(@PathVariable Long id) {
        NoteService.NoteFileResult result = noteService.getNoteFile(id);
        if (result == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + result.note().getTopic() + ".pdf\"")
                .body(new InputStreamResource(result.stream()));
    }

    @GetMapping("/college-notes")
    public ResponseEntity<java.util.List<Note>> getCollegeNotes(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(noteService.getCollegeNotes(
                userDetails.getUser().getCollege().getCollegeName(),
                userDetails.getId()));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Note> updateNote(
            @PathVariable Long id,
            @RequestBody NoteUpdateRequest updateData,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Note updated = noteService.updateNote(id, userDetails.getId(),
                updateData.getSemester(), updateData.getSubject(),
                updateData.getTopic(), updateData.getSession());
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteNote(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        noteService.deleteNote(id, userDetails.getId());
        return ResponseEntity.ok(new MessageResponse(
                "Note with ID " + id + " was successfully deleted."));
    }
}
