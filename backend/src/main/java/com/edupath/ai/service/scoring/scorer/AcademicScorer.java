package com.edupath.ai.service.scoring.scorer;

import com.edupath.ai.entity.Student;
import com.edupath.ai.service.scoring.DimensionScorer;
import com.edupath.ai.service.scoring.model.ScoringContext;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class AcademicScorer implements DimensionScorer {

    @Override
    public void score(ScoringContext context) {
        Student student = context.getStudent();
        
        double math = student.getMathMarks() != null ? student.getMathMarks() : 0.0;
        double science = student.getScienceMarks() != null ? student.getScienceMarks() : 0.0;
        double english = student.getEnglishMarks() != null ? student.getEnglishMarks() : 0.0;
        
        double academicAvg = (math + science + english) / 3.0;

        boolean isRoteLearner = (academicAvg > 75.0 && context.getRoteRiskTotal() > 0);
        context.setRoteLearnerFlag(isRoteLearner);

        // The user explicitly requested to remove the 0.1x severe penalty for now.
        
        context.setAcademicScore(BigDecimal.valueOf(academicAvg));
    }
}
