package com.edupath.ai.service.recommendation.v2;

import com.edupath.ai.entity.FeatureSnapshot;
import com.edupath.ai.entity.course.CourseProfile;
import com.edupath.ai.entity.course.CourseProfileStatus;
import com.edupath.ai.repository.course.CourseProfileRepository;
import com.edupath.ai.service.recommendation.v2.model.CourseFitResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CourseRecommendationRanker {

    private final CourseProfileRepository courseProfileRepository;
    private final CourseFitCalculator courseFitCalculator;

    public List<CourseFitResult> generateRankedRecommendations(FeatureSnapshot snapshot, int topN) {
        List<CourseProfile> activeProfiles = courseProfileRepository.findByStatus(CourseProfileStatus.ACTIVE);

        if (activeProfiles.isEmpty()) {
            log.warn("No ACTIVE CourseProfiles found in the database. Ranking will return empty.");
        } else {
            log.debug("Evaluating {} ACTIVE CourseProfiles for V2 recommendation.", activeProfiles.size());
        }

        List<CourseFitResult> results = new ArrayList<>();
        for (CourseProfile profile : activeProfiles) {
            results.add(courseFitCalculator.calculateFit(snapshot, profile));
        }

        results.sort((a, b) -> {
            int cmp = b.getCourseFit().compareTo(a.getCourseFit());
            if (cmp != 0) return cmp;
            cmp = b.getInterestCompatibility().compareTo(a.getInterestCompatibility());
            if (cmp != 0) return cmp;
            cmp = b.getAptitudeCompatibility().compareTo(a.getAptitudeCompatibility());
            if (cmp != 0) return cmp;
            return a.getCourseId().compareTo(b.getCourseId());
        });

        List<CourseFitResult> topResults = results.stream().limit(topN).toList();
        for (int i = 0; i < topResults.size() - 1; i++) {
            CourseFitResult current = topResults.get(i);
            CourseFitResult next = topResults.get(i + 1);
            if (current.getCourseFit().subtract(next.getCourseFit()).abs().compareTo(BigDecimal.ONE) <= 0) {
                current.setCloseScoreTie(true);
                next.setCloseScoreTie(true);
            }
        }
        return topResults;
    }
}
