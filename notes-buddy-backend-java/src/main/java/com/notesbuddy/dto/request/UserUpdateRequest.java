package com.notesbuddy.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserUpdateRequest {
    private String name;
    private Integer startYear;
    private Integer endYear;
}
