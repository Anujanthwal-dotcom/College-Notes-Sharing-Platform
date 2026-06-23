package com.notesbuddy.service;

import com.notesbuddy.dto.request.SearchNotesRequest;
import com.notesbuddy.dto.response.SearchResponse;
import com.notesbuddy.entity.Note;
import com.notesbuddy.entity.User;
import com.notesbuddy.repository.NoteRepository;
import jakarta.persistence.criteria.Predicate;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Slf4j
public class NoteService {

    private final NoteRepository noteRepository;
    private final ScannerService scannerService;
    private final StorageService storageService;

    public long getNotesCount() {
        return noteRepository.count();
    }

    public Note uploadFile(MultipartFile file, Integer semester, String topic,
                            String subject, String session, User user) {
        scannerService.scanBuffer(getBytesSafe(file), file.getOriginalFilename());

        String fileKey = storageService.upload(file, user.getId());

        Note note = new Note();
        note.setFileKey(fileKey);
        note.setSemester(semester);
        note.setSubject(subject);
        note.setTopic(topic);
        note.setSession(session);
        note.setUser(user);
        note.setCollege(user.getCollege());
        note.setCourse(user.getCourse());

        return noteRepository.save(note);
    }

    public NoteFileResult getNoteFile(Long noteId) {
        Note note = noteRepository.findById(noteId).orElse(null);
        if (note == null) return null;

        InputStream stream = storageService.getFileStream(note.getFileKey());
        return new NoteFileResult(stream, note);
    }

    public List<Note> getUserNotes(User user) {
        return noteRepository.findByUserIdWithDetails(user.getId());
    }

    public List<Note> getCollegeNotes(String collegeName, Long currentUserId) {
        return noteRepository.findByCollegeNameExcludingUser(collegeName, currentUserId);
    }

    public void deleteNote(Long id, Long userId) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Note not found"));
        if (!note.getUser().getId().equals(userId)) {
            throw new RuntimeException("You are not authorized to delete this note.");
        }
        noteRepository.deleteById(id);
    }

    public Note updateNote(Long id, Long userId, Integer semester, String subject,
                            String topic, String session) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Note not found"));
        if (!note.getUser().getId().equals(userId)) {
            throw new RuntimeException("You are not authorized to update this note.");
        }
        if (semester != null) note.setSemester(semester);
        if (subject != null) note.setSubject(subject);
        if (topic != null) note.setTopic(topic);
        if (session != null) note.setSession(session);
        return noteRepository.save(note);
    }

    public SearchResponse<Note> searchNotes(SearchNotesRequest queryDto) {
        Specification<Note> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (queryDto.getSearchTerm() != null && !queryDto.getSearchTerm().isBlank()) {
                String pattern = "%" + queryDto.getSearchTerm().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("subject")), pattern),
                        cb.like(cb.lower(root.get("topic")), pattern)
                ));
            }
            if (queryDto.getSemester() != null) {
                predicates.add(cb.equal(root.get("semester"), queryDto.getSemester()));
            }
            if (queryDto.getSubject() != null && !queryDto.getSubject().isBlank()) {
                predicates.add(cb.equal(root.get("subject"), queryDto.getSubject()));
            }
            if (queryDto.getSession() != null && !queryDto.getSession().isBlank()) {
                predicates.add(cb.equal(root.get("session"), queryDto.getSession()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Pageable pageable = queryDto.toPageable();
        Page<Note> page = noteRepository.findAll(spec, pageable);

        return new SearchResponse<>(
                page.getContent(),
                new SearchResponse.Meta(
                        page.getTotalElements(),
                        queryDto.getPage(),
                        queryDto.getLimit(),
                        page.getTotalPages()
                )
        );
    }

    private byte[] getBytesSafe(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (Exception e) {
            throw new RuntimeException("Failed to read file bytes");
        }
    }

    public record NoteFileResult(InputStream stream, Note note) {}
}
