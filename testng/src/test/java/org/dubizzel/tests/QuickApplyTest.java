package org.dubizzel.tests;

import org.dubizzel.utils.WebDriverManager;
import org.dubizzel.utils.WebDriverUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.*;
import java.time.Duration;
import java.util.List;

/**
 * TestNG test case for TC_JOBS_001
 * Verifies that a user can successfully apply to a job from the Jobs section on Dubizzle
 */
public class QuickApplyTest {
    
    private WebDriverManager webDriverManager;
    private WebDriver driver;
    private WebDriverWait wait;
    private Actions actions;
    
    @BeforeClass
    public void setUp() {
        webDriverManager = new WebDriverManager();
        driver = webDriverManager.getDriver();
        wait = webDriverManager.getWait();
        actions = new Actions(driver);
        
        // Navigate to Dubizzle homepage
        webDriverManager.navigateToDubizzle();
        
        // Login with credentials using WebDriverManager's login method
        webDriverManager.login();
        
        // Add a significant delay after login to ensure login completes fully
        System.out.println("Waiting for login to complete fully before proceeding...");
        WebDriverUtils.safeSleep(5000);
    }
    
    @Test(priority = 1, description = "Navigate to Jobs section", groups = {"job-application"})
    public void testNavigateToJobsSection() {
        System.out.println("Navigating to Jobs section...");
        driver.get("https://www.dubizzle.com.eg/en/jobs/");
        
        // Wait for job listings to load
        try {
            WebElement jobListing = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//li[@aria-label='Listing']")));
            Assert.assertNotNull(jobListing, "Job listings should be present");
            System.out.println("Job listings loaded successfully");
        } catch (Exception e) {
            // Try alternative selectors if the main one fails
            try {
                boolean jobListingsLoaded = wait.until(ExpectedConditions.or(
                        ExpectedConditions.presenceOfElementLocated(By.xpath("//div[contains(@class, 'listings-container')]")),
                        ExpectedConditions.presenceOfElementLocated(By.xpath("//div[contains(@class, 'a52608cc')]")),
                        ExpectedConditions.presenceOfElementLocated(By.xpath("//div[contains(@class, '_7e3920c1')]"))
                ));
                Assert.assertTrue(jobListingsLoaded, "Job listings should be present using alternative selectors");
            } catch (Exception ex) {
                Assert.fail("Failed to load job listings: " + ex.getMessage());
            }
        }
        
        WebDriverUtils.safeSleep(2000);
    }
    
    @Test(priority = 2, dependsOnMethods = "testNavigateToJobsSection", description = "Find and click Quick Apply button", groups = {"job-application"})
    public void testClickQuickApplyButton() {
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
        
        Assert.assertFalse(quickApplyButtons.isEmpty(), "Quick Apply buttons should be found on the page");
        System.out.println("Found " + quickApplyButtons.size() + " Quick Apply buttons");
        
        // Click the first Quick Apply button using WebDriverUtils
        WebElement firstQuickApplyButton = quickApplyButtons.get(0);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'});", 
                firstQuickApplyButton
        );
        WebDriverUtils.safeSleep(1000);
        
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", firstQuickApplyButton);
        WebDriverUtils.safeSleep(3000);
        
        // Wait for application form to load and verify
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
        
        Assert.assertTrue(formLoaded, "Application form should be loaded");
        System.out.println("Application form detected");
    }
    
    @Test(priority = 3, dependsOnMethods = "testClickQuickApplyButton", description = "Fill application form with test data", groups = {"job-application"})
    public void testFillApplicationForm() {
        System.out.println("Filling application form...");
        WebDriverUtils.safeSleep(2000);
        
        try {
            // Fill phone number using WebDriverUtils
            WebElement phoneField = wait.until(ExpectedConditions.elementToBeClickable(By.id("phoneNumber")));
            clearAndFill(phoneField, WebDriverManager.setting("DUBIZZLE_PHONE") != null ? WebDriverManager.setting("DUBIZZLE_PHONE") : "+200000000000");
            
            // Fill email
            WebElement emailField = driver.findElement(By.id("email"));
            clearAndFill(emailField, "test@example.com");
            
            // Fill location if exists - without Enter key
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
    
    @Test(priority = 4, dependsOnMethods = "testFillApplicationForm", description = "Submit application and verify success", groups = {"job-application"})
    public void testSubmitApplicationAndVerify() {
        // This sends a real application to a real employer, so it only runs on request.
        if (!"true".equals(WebDriverManager.setting("DUBIZZLE_SUBMIT_APPLICATION"))) {
            throw new SkipException("Set DUBIZZLE_SUBMIT_APPLICATION=true to send the application");
        }
        System.out.println("Submitting application form...");
        
        // Find the final Quick Apply button using xpath
        WebElement finalSubmitButton;
        try {
            // Strategy 1: Using class and text content
            List<WebElement> buttons = driver.findElements(
                By.xpath("//button[@class='_7495fb99' and .//span[contains(text(), 'Quick Apply')]]")
            );
            
            Assert.assertFalse(buttons.isEmpty(), "Quick Apply submit button should be found on the page");
            finalSubmitButton = buttons.get(0);
            System.out.println("Found submit button using strategy 1");
            
            // Scroll into view first and wait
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
        
        // Verify successful submission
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
        
        Assert.assertTrue(isSuccessful, "Job application should be successfully submitted");
        System.out.println("Job application was successfully submitted");
    }
    
    @AfterClass
    public void tearDown() {
        // Close the browser after all tests have completed
        if (webDriverManager != null) {
            webDriverManager.closeBrowser();
        }
    }
}
