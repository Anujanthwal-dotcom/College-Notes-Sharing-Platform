package com.notesbuddy.service;

import com.notesbuddy.entity.College;
import com.notesbuddy.repository.CollegeRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CollegeService {

    private final CollegeRepository collegeRepository;

    public College saveCollege(String collegeName, String collegeCode) {
        return collegeRepository.findByCollegeNameIgnoreCase(collegeName)
                .orElseGet(() -> {
                    College college = new College();
                    college.setCollegeName(collegeName);
                    college.setCollegeCode(collegeCode);
                    return collegeRepository.save(college);
                });
    }

    public List<College> getAllColleges() {
        return collegeRepository.findAll();
    }
}
