package com.edupath.ai.repository;

import com.edupath.ai.entity.FeatureSnapshot;
import com.edupath.ai.entity.QuizSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FeatureSnapshotRepository extends JpaRepository<FeatureSnapshot, Long> {
    Optional<FeatureSnapshot> findByQuizSession(QuizSession quizSession);
}
