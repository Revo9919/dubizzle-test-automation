package runners;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

/**
 * Runner class for the remove_from_wishlist feature
 */
@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/features/remove_from_wishlist.feature",
        glue = "stepdefinitions",
        plugin = {"pretty", "html:target/remove-wishlist-report.html"},
        monochrome = true
)
public class RemoveFromWishlistRunner {
    // This class serves as an entry point for running the remove from wishlist tests
}