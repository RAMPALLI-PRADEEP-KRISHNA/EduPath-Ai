package com.edupath.ai.repository;

import com.edupath.ai.entity.V2Recommendation;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface V2RecommendationRepository extends JpaRepository<V2Recommendation, Long> {
    @EntityGraph(attributePaths = {"course", "courseProfile"})
    List<V2Recommendation> findByQuizSessionIdOrderByRankOrderAsc(Long quizSessionId);
    boolean existsByQuizSessionId(Long quizSessionId);
}
