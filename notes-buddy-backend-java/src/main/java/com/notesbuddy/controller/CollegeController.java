package com.notesbuddy.controller;

import com.notesbuddy.entity.College;
import com.notesbuddy.service.CollegeService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/college")
@RequiredArgsConstructor
public class CollegeController {

    private final CollegeService collegeService;

    @GetMapping("/list")
    public ResponseEntity<List<College>> getColleges() {
        return ResponseEntity.ok(collegeService.getAllColleges());
    }
}
