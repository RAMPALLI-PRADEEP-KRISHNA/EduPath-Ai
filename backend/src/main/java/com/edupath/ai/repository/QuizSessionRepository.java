package com.edupath.ai.repository;

import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuizSessionRepository extends JpaRepository<QuizSession, Long> {

    List<QuizSession> findByStudentOrderByStartedAtDesc(Student student);

    Optional<QuizSession> findFirstByStudentAndStatusOrderByStartedAtDesc(Student student, com.edupath.ai.entity.QuizSessionStatus status);

    Optional<QuizSession> findByIdAndStudent(Long id, Student student);
}
