package runners;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

/**
 * Runner class for the quick_apply_job feature
 */
@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/features/quick_apply_job.feature",
        glue = "stepdefinitions",
        plugin = {"pretty", "html:target/job-application-report.html"},
        monochrome = true
)
public class JobApplicationRunner {
    // This class serves as an entry point for running the job application tests
}