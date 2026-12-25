package com.edupath.ai.controller;

import com.edupath.ai.dto.student.StudentResponse;
import com.edupath.ai.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping("/me")
    public StudentResponse me() {
        return studentService.getCurrentStudent();
    }

    @org.springframework.web.bind.annotation.PutMapping("/me")
    public StudentResponse updateProfile(@jakarta.validation.Valid @org.springframework.web.bind.annotation.RequestBody com.edupath.ai.dto.student.StudentProfileRequest request) {
        return studentService.updateProfile(request);
    }
}
