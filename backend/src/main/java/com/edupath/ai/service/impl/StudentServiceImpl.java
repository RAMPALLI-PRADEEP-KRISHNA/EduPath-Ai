package com.edupath.ai.service.impl;

import com.edupath.ai.dto.mapper.EntityMapper;
import com.edupath.ai.dto.student.StudentProfileRequest;
import com.edupath.ai.dto.student.StudentResponse;
import com.edupath.ai.entity.Student;
import com.edupath.ai.repository.StudentRepository;
import com.edupath.ai.security.SecurityUtils;
import com.edupath.ai.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getCurrentStudent() {

        String email = SecurityUtils.getCurrentUsername();

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return EntityMapper.toStudentResponse(student);
    }

    @Override
    @Transactional
    public StudentResponse updateProfile(StudentProfileRequest request) {
        String email = SecurityUtils.getCurrentUsername();

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        student.setFullName(request.getFullName());
        student.setDateOfBirth(request.getDateOfBirth());
        
        if (request.getGender() != null && !request.getGender().isEmpty()) {
            try {
                student.setGender(com.edupath.ai.entity.Gender.valueOf(request.getGender().toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid gender value: {}", request.getGender());
            }
        }
        
        student.setCurrentClass(request.getCurrentClass());
        student.setBoard(request.getBoard());
        student.setState(request.getState());
        student.setCity(request.getCity());
        student.setSchoolName(request.getSchoolName());
        student.setInterests(request.getInterests());

        Student updated = studentRepository.save(student);
        return EntityMapper.toStudentResponse(updated);
    }
}
