package com.notesbuddy.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SignupRequest {
    @NotBlank
    private String name;

    @NotBlank
    private String collegeCode;

    @NotBlank
    private String collegeName;

    @NotBlank
    private String course;

    @NotBlank
    @Size(min = 6)
    private String password;

    @NotNull
    @Min(1900)
    @Max(2100)
    private Integer startYear;

    @NotNull
    @Min(1900)
    @Max(2100)
    private Integer endYear;

    @NotBlank
    @JsonProperty("registration_token")
    private String registrationToken;
}
