package com.edupath.ai.repository;

import com.edupath.ai.entity.QuizSession;
import com.edupath.ai.entity.Recommendation;
import com.edupath.ai.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {

    List<Recommendation> findByQuizSessionOrderByRankOrderAsc(QuizSession quizSession);

    List<Recommendation> findByStudentOrderByCreatedAtDesc(Student student);
}
