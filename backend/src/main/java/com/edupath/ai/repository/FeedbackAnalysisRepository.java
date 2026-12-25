package com.edupath.ai.repository;

import com.edupath.ai.entity.FeedbackAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FeedbackAnalysisRepository extends JpaRepository<FeedbackAnalysis, Long> {
}
