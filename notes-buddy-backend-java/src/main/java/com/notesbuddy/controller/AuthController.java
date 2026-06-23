package com.notesbuddy.controller;

import com.notesbuddy.dto.request.AuthRequest;
import com.notesbuddy.dto.request.OtpRequest;
import com.notesbuddy.dto.request.SignupRequest;
import com.notesbuddy.dto.request.VerifyOtpRequest;
import com.notesbuddy.dto.response.AuthResponse;
import com.notesbuddy.dto.response.RegistrationTokenResponse;
import com.notesbuddy.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest data) {
        return ResponseEntity.ok(authService.login(data.getEmail(), data.getPassword()));
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignupRequest data) {
        return ResponseEntity.ok(authService.signup(data));
    }

    @PostMapping("/get-otp")
    public ResponseEntity<Boolean> getOtp(@Valid @RequestBody OtpRequest data) {
        return ResponseEntity.ok(authService.sendOTP(data.getEmail()));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<RegistrationTokenResponse> verifyOtp(
            @Valid @RequestBody VerifyOtpRequest data) {
        return ResponseEntity.ok(authService.verifyOTP(data.getEmail(), data.getOtp()));
    }
}
