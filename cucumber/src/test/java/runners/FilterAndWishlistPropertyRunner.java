package runners;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

/**
 * Runner class for the FilterAndWishlistPropertyTest feature
 */
@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/features/FilterAndWishlistPropertyTest.feature",
        glue = "stepdefinitions",
        plugin = {"pretty", "html:target/filter-wishlist-report.html"},
        monochrome = true
)
public class FilterAndWishlistPropertyRunner {
    // This class serves as an entry point for running the filter and wishlist tests
}