package com.edupath.ai;

import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

public class TargetTestRunner {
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

        System.out.println("Executing target unit test classes...");
        launcher.execute(request);

        TestExecutionSummary summary = listener.getSummary();
        System.out.println("\n========================================================");
        System.out.println("TEST EXECUTION SUMMARY");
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
            System.out.println("\nALL EXECUTED TESTS PASSED SUCCESSFULLY.");
            System.exit(0);
        }
    }
}
