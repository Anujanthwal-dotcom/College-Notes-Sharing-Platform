package com.notesbuddy.controller;

import com.notesbuddy.dto.response.AnalyticsResponse;
import com.notesbuddy.dto.response.MessageResponse;
import com.notesbuddy.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/analytics")
    public ResponseEntity<AnalyticsResponse> getAnalytics() {
        return ResponseEntity.ok(adminService.getAnalytics());
    }

    @DeleteMapping("/reset-application")
    public ResponseEntity<MessageResponse> resetApplication() {
        return ResponseEntity.ok(adminService.resetApplication());
    }
}
