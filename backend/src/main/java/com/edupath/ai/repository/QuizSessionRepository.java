package com.edupath.ai.repository;

import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.entity.QuizSessionStatus;
import com.edupath.ai.entity.Student;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuizSessionRepository extends JpaRepository<QuizSession, Long> {

    List<QuizSession> findByStudentOrderByStartedAtDesc(Student student);

    Optional<QuizSession> findFirstByStudentAndStatusOrderByStartedAtDesc(Student student, QuizSessionStatus status);

    Optional<QuizSession> findByIdAndStudent(Long id, Student student);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT q FROM QuizSession q WHERE q.id = :id AND q.student = :student")
    Optional<QuizSession> findByIdAndStudentForUpdate(@Param("id") Long id, @Param("student") Student student);
}
