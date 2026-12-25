package com.edupath.ai.repository;

import com.edupath.ai.entity.Answer;
import com.edupath.ai.entity.QuizSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Long> {

    Optional<Answer> findByQuizSessionAndQuestionId(QuizSession quizSession, Long questionId);

    List<Answer> findByQuizSession(QuizSession quizSession);

    List<Answer> findByQuizSessionOrderByAnsweredAtDesc(QuizSession quizSession);

    long countByQuizSession(QuizSession quizSession);

    @Query("SELECT a.quizSession.id, COUNT(a) FROM Answer a WHERE a.quizSession IN :sessions GROUP BY a.quizSession.id")
    List<Object[]> countAnswersByQuizSessions(@Param("sessions") List<QuizSession> sessions);
}
