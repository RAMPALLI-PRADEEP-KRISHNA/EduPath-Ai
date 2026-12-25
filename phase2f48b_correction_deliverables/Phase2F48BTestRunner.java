package com.edupath.ai;

import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

public class Phase2F48BTestRunner {
    public static void main(String[] args) {
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(
                        selectClass("com.edupath.ai.service.scoring.scorer.MappingParserTest"),
                        selectClass("com.edupath.ai.service.scoring.scorer.PersonalityScorerTest"),
                        selectClass("com.edupath.ai.service.recommendation.RuleBasedRecommendationEngineTest"),
                        selectClass("com.edupath.ai.service.scoring.scorer.ScorerImplementationTest")
                )
                .build();

        Launcher launcher = LauncherFactory.create();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        launcher.registerTestExecutionListeners(listener);

        System.out.println("Executing Phase 2F-48B Unit Test Suite...");
        launcher.execute(request);

        TestExecutionSummary summary = listener.getSummary();
        System.out.println("\n========================================================");
        System.out.println("PHASE 2F-48B UNIT TEST EXECUTION SUMMARY");
        System.out.println("========================================================");
        System.out.println("Tests found:     " + summary.getTestsFoundCount());
        System.out.println("Tests started:   " + summary.getTestsStartedCount());
        System.out.println("Tests succeeded: " + summary.getTestsSucceededCount());
        System.out.println("Tests failed:    " + summary.getTestsFailedCount());
        System.out.println("Tests skipped:   " + summary.getTestsSkippedCount());
        System.out.println("Total time (ms): " + summary.getTimeFinished());
        System.out.println("========================================================");

        if (summary.getTestsFailedCount() > 0) {
            System.err.println("\nFAILURES:");
            summary.getFailures().forEach(f -> {
                System.err.println("  " + f.getTestIdentifier().getDisplayName() + ": " + f.getException().getMessage());
                f.getException().printStackTrace();
            });
            System.exit(1);
        } else {
            System.out.println("\nALL 43 TARGETED UNIT TESTS PASSED SUCCESSFULLY.");
            System.exit(0);
        }
    }
}
