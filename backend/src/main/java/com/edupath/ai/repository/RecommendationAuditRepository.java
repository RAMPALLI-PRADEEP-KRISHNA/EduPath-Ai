package com.edupath.ai.repository;

import com.edupath.ai.entity.RecommendationAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RecommendationAuditRepository extends JpaRepository<RecommendationAudit, Long> {
}
