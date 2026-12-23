package stepdefinitions;

import io.cucumber.java.en.Given;
import org.dubizzel.utils.WebDriverManager;
import org.dubizzel.utils.WebDriverUtils;
import org.openqa.selenium.WebDriver;

/**
 * Common step definitions shared across different feature files
 */
public class CommonSteps {
    
    private static WebDriverManager webDriverManager;
    
    /**
     * Get the shared WebDriverManager instance
     * @return WebDriverManager instance
     */
    public static WebDriverManager getWebDriverManager() {
        if (webDriverManager == null) {
            webDriverManager = new WebDriverManager();
        }
        return webDriverManager;
    }
    
    /**
     * Navigate to the Dubizzle homepage
     */
    @Given("the user is on the Dubizzle homepage")
    public void userIsOnDubizzleHomepage() {
        getWebDriverManager().navigateToDubizzle();
    }
    
    /**
     * Log in to Dubizzle with provided credentials
     */
    @Given("the user logs in with the test account")
    public void userLogsIn() {
        getWebDriverManager().login();
        // Add additional wait to ensure login completes fully
        System.out.println("Waiting for login to complete fully before proceeding...");
        WebDriverUtils.safeSleep(3000);
    }
    
    /**
     * Close the browser - to be called from @After methods in step classes
     */
    public static void closeBrowser() {
        if (webDriverManager != null) {
            webDriverManager.closeBrowser();
            webDriverManager = null;
        }
    }
}
