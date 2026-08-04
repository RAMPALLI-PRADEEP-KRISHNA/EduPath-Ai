package com.edupath.ai.service;

import com.edupath.ai.dto.student.StudentProfileRequest;
import com.edupath.ai.dto.student.StudentResponse;

public interface StudentService {

    StudentResponse getCurrentStudent();

    StudentResponse updateProfile(StudentProfileRequest request);
}
