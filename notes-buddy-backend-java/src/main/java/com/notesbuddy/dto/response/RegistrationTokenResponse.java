package com.notesbuddy.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class RegistrationTokenResponse {
    @JsonProperty("registration_token")
    private String registrationToken;
}
