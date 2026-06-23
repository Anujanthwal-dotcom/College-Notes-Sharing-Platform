package com.notesbuddy.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NoteUpdateRequest {
    private Integer semester;
    private String subject;
    private String topic;
    private String session;
}
