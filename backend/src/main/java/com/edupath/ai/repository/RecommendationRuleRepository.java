package com.edupath.ai.repository;

import com.edupath.ai.entity.RecommendationRule;
import com.edupath.ai.entity.RuleVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecommendationRuleRepository extends JpaRepository<RecommendationRule, Long> {
    List<RecommendationRule> findByVersion(RuleVersion version);
}
