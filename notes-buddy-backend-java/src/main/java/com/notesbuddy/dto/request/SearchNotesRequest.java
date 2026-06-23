package com.notesbuddy.dto.request;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@Getter
@Setter
public class SearchNotesRequest {
    private String searchTerm;
    private Integer semester;
    private String course;
    private String subject;
    private String session;
    private Integer page = 1;
    private Integer limit = 10;

    public Pageable toPageable() {
        return PageRequest.of(page - 1, limit);
    }
}
