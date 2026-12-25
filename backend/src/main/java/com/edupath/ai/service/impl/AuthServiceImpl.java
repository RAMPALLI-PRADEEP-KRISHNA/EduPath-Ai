package com.edupath.ai.service.impl;

import com.edupath.ai.config.JwtProperties;
import com.edupath.ai.dto.auth.AuthResponse;
import com.edupath.ai.dto.auth.LoginRequest;
import com.edupath.ai.dto.auth.RegisterRequest;
import com.edupath.ai.entity.Student;
import com.edupath.ai.repository.StudentRepository;
import com.edupath.ai.security.JwtService;
import com.edupath.ai.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {

        if (studentRepository.existsByEmail(request.getEmail())) {
            log.warn("Registration failed: email already exists [{}]", request.getEmail());
            throw new IllegalStateException("Email already exists");
        }

        Student student = Student.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .currentClass(request.getCurrentClass())
                .board(request.getBoard())
                .state(request.getState())
                .role(com.edupath.ai.entity.Role.STUDENT)
                .enabled(true)
                .build();

        studentRepository.save(student);

        log.info("Student registered successfully [{}]", student.getEmail());

        String accessToken = jwtService.generateAccessToken(student.getEmail(), student.getRole().name());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken("")
                .tokenType("Bearer")
                .expiresIn(jwtProperties.getAccessTokenExpirationMs())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        Student student = studentRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.warn("Login failed: email not found [{}]", request.getEmail());
                    return new org.springframework.security.authentication.BadCredentialsException("Invalid credentials");
                });

        if (!passwordEncoder.matches(request.getPassword(), student.getPasswordHash())) {
            log.warn("Login failed: wrong password for [{}]", request.getEmail());
            throw new org.springframework.security.authentication.BadCredentialsException("Invalid credentials");
        }

        log.info("Student logged in successfully [{}]", student.getEmail());

        String accessToken = jwtService.generateAccessToken(student.getEmail(), student.getRole().name());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken("")
                .tokenType("Bearer")
                .expiresIn(jwtProperties.getAccessTokenExpirationMs())
                .build();
    }
}

