package stepdefinitions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import org.dubizzel.utils.WebDriverManager;
import org.dubizzel.utils.WebDriverUtils;
import org.junit.Assert;
import org.junit.Assume;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class JobApplicationSteps {
    private WebDriver driver;
    private WebDriverWait wait;
    private Actions actions;
    private WebDriverManager webDriverManager;
    
    @Before
    public void setup() {
        webDriverManager = CommonSteps.getWebDriverManager();
        driver = webDriverManager.getDriver();
        wait = webDriverManager.getWait();
        actions = new Actions(driver);
    }
    
    @When("the user navigates to the Jobs section")
    public void userNavigatesToJobsSection() {
        System.out.println("Navigating to Jobs section...");
        driver.get("https://www.dubizzle.com.eg/en/jobs/");
        WebDriverUtils.safeSleep(2000);
    }
    
    @Then("job listings should be visible on the page")
    public void jobListingsShouldBeVisible() {
        try {
            WebElement jobListing = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//li[@aria-label='Listing']")));
            Assert.assertNotNull("Job listings should be present", jobListing);
            System.out.println("Job listings loaded successfully");
        } catch (Exception e) {
            // Try alternative selectors if the main one fails
            try {
                boolean jobListingsLoaded = wait.until(ExpectedConditions.or(
                        ExpectedConditions.presenceOfElementLocated(By.xpath("//div[contains(@class, 'listings-container')]")),
                        ExpectedConditions.presenceOfElementLocated(By.xpath("//div[contains(@class, 'a52608cc')]")),
                        ExpectedConditions.presenceOfElementLocated(By.xpath("//div[contains(@class, '_7e3920c1')]"))
                ));
                Assert.assertTrue("Job listings should be present using alternative selectors", jobListingsLoaded);
            } catch (Exception ex) {
                Assert.fail("Failed to load job listings: " + ex.getMessage());
            }
        }
    }
    
    @When("the user clicks on a Quick Apply button")
    public void userClicksQuickApplyButton() {
        System.out.println("Searching for a job listing with Quick Apply button...");
        
        // Find Quick Apply buttons using multiple selector strategies
        List<WebElement> quickApplyButtons = driver.findElements(
                By.xpath("//button[@class='_9f307df5 _27154c33' and .//span[contains(text(), 'Quick Apply')]]")
        );
        
        if (quickApplyButtons.isEmpty()) {
            quickApplyButtons = driver.findElements(
                    By.xpath("//button[.//img[contains(@src, 'QuickApply')] or .//span[contains(text(), 'Quick Apply')]]")
            );
        }
        
        Assert.assertFalse("Quick Apply buttons should be found on the page", quickApplyButtons.isEmpty());
        System.out.println("Found " + quickApplyButtons.size() + " Quick Apply buttons");
        
        // Click the first Quick Apply button
        WebElement firstQuickApplyButton = quickApplyButtons.get(0);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'});", 
                firstQuickApplyButton
        );
        WebDriverUtils.safeSleep(1000);
        
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", firstQuickApplyButton);
        WebDriverUtils.safeSleep(3000);
    }
    
    @Then("the job application form should be displayed")
    public void jobApplicationFormShouldBeDisplayed() {
        boolean formLoaded = false;
        try {
            formLoaded = wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//form[@class='faf566ae']")),
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@class='_9b489de4']")),
                    ExpectedConditions.visibilityOfElementLocated(By.id("phoneNumber")),
                    ExpectedConditions.visibilityOfElementLocated(By.id("email"))
            ));
        } catch (Exception e) {
            Assert.fail("Application form did not load: " + e.getMessage());
        }
        
        Assert.assertTrue("Application form should be loaded", formLoaded);
        System.out.println("Application form detected");
    }
    
    @When("the user fills the application form with test data")
    public void userFillsApplicationFormWithTestData() {
        System.out.println("Filling application form...");
        WebDriverUtils.safeSleep(2000);
        
        try {
            // Fill phone number
            WebElement phoneField = wait.until(ExpectedConditions.elementToBeClickable(By.id("phoneNumber")));
            clearAndFill(phoneField, WebDriverManager.setting("DUBIZZLE_PHONE") != null ? WebDriverManager.setting("DUBIZZLE_PHONE") : "+200000000000");
            
            // Fill email
            WebElement emailField = driver.findElement(By.id("email"));
            clearAndFill(emailField, "test@example.com");
            
            // Fill location if exists
            try {
                WebElement locationField = driver.findElement(By.id("Location"));
                clearAndFill(locationField, "Alexandria, Egypt");
                System.out.println("Location cleared and filled");
            } catch (Exception e) {
                // Field not required
            }
            
            // Fill city if exists 
            try {
                WebElement cityField = driver.findElement(By.id("City"));
                clearAndFill(cityField, "Abu Qir");
                System.out.println("City cleared and filled");
            } catch (Exception e) {
                // Field not required
            }
            
            // Fill current job
            try {
                WebElement jobField = driver.findElement(By.id("currentJob"));
                clearAndFill(jobField, "tester");
            } catch (Exception e) {
                // Field not required
            }
            
            // Fill experience description if exists
            try {
                WebElement experienceField = driver.findElement(By.id("experienceDescription"));
                clearAndFill(experienceField, "Software Engineer with testing experience");
            } catch (Exception e) {
                // Field not required
            }
            
            // Select experience level
            try {
                driver.findElement(By.id("experienceLevel")).click();
                WebDriverUtils.safeSleep(1000);
                WebElement experienceOption = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//div[contains(@class, 'e0bec6fb')]//div[text()='1-3 Years' or contains(text(), '1-3 Years')]")));
                experienceOption.click();
            } catch (Exception e) {
                // Dropdown not required
            }
            
            // Select education level
            try {
                driver.findElement(By.id("educationLevel")).click();
                WebDriverUtils.safeSleep(1000);
                WebElement educationOption = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//div[contains(@class, 'e0bec6fb')]//div[text()='Student' or contains(text(), 'Student')]")));
                educationOption.click();
            } catch (Exception e) {
                // Dropdown not required
            }
            
            System.out.println("Application form filled with test data");
        } catch (Exception e) {
            Assert.fail("Error filling application form: " + e.getMessage());
        }
    }
    
    @When("the user submits the application")
    public void userSubmitsApplication() {
        // This sends a real application to a real employer, so it only runs on request.
        Assume.assumeTrue("Set DUBIZZLE_SUBMIT_APPLICATION=true to send the application",
                "true".equals(WebDriverManager.setting("DUBIZZLE_SUBMIT_APPLICATION")));
        System.out.println("Submitting application form...");
        
        try {
            // Find the final Quick Apply button using xpath
            List<WebElement> buttons = driver.findElements(
                By.xpath("//button[@class='_7495fb99' and .//span[contains(text(), 'Quick Apply')]]")
            );
            
            Assert.assertFalse("Quick Apply submit button should be found on the page", buttons.isEmpty());
            WebElement finalSubmitButton = buttons.get(0);
            System.out.println("Found submit button");
            
            // Scroll into view and wait
            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', behavior: 'smooth'});", 
                finalSubmitButton
            );
            WebDriverUtils.safeSleep(1500);
            
            // Click the button using Actions API
            actions.moveToElement(finalSubmitButton).click().build().perform();
            System.out.println("Clicked submit button using Actions API");
            
            // Wait for submission to complete
            WebDriverUtils.safeSleep(5000);
        } catch (Exception e) {
            Assert.fail("Failed to find or click submit button: " + e.getMessage());
        }
    }
    
    @Then("the application should be successfully submitted")
    public void applicationShouldBeSuccessfullySubmitted() {
        System.out.println("Verifying successful submission...");
        
        WebDriverWait longWait = new WebDriverWait(driver, Duration.ofSeconds(15));
        boolean isSuccessful = false;
        
        try {
            // Look for the specific success dialog with "Application sent!" text
            WebElement applicationSentMessage = longWait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//span[contains(@class, 'b838025b') and text()='Application sent!']")
            ));
            
            isSuccessful = applicationSentMessage != null && applicationSentMessage.isDisplayed();
            System.out.println("Found 'Application sent!' success message");
        } catch (Exception e) {
            // If specific message not found, continue with general checks
            System.out.println("Specific success message not found, trying other indicators...");
            
            try {
                isSuccessful = longWait.until(ExpectedConditions.or(
                        ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(text(), 'successfully')]")),
                        ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[contains(@class, 'success-message')]")),
                        ExpectedConditions.urlContains("success"),
                        ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(text(), 'Application sent')]"))
                ));
            } catch (Exception ex) {
                isSuccessful = false;
            }
        }
        
        Assert.assertTrue("Job application should be successfully submitted", isSuccessful);
        System.out.println("Job application was successfully submitted");
    }
    
    /**
     * Helper method to clear a field and fill it with new text
     */
    private void clearAndFill(WebElement element, String text) {
        element.click();
        element.clear();
        element.sendKeys(Keys.CONTROL + "a");
        element.sendKeys(Keys.DELETE);
        WebDriverUtils.safeSleep(500);
        element.sendKeys(text);
    }
    
    @After
    public void tearDown() {
        // Let the CommonSteps class handle browser cleanup
        CommonSteps.closeBrowser();
    }
}
