package org.dubizzel.utils;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

/**
 * Common utility class to manage WebDriver operations
 * Handles browser initialization, login, and common operations
 */
public class WebDriverManager {
    
    private WebDriver driver;
    private WebDriverWait wait;
    
    /**
     * Initialize the WebDriver with default configuration
     */
    public WebDriverManager() {
        initializeDriver();
    }
    
    /**
     * Set up the WebDriver with Chrome options
     */
    private void initializeDriver() {
        // Selenium finds or downloads the matching ChromeDriver by itself.
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        
        // Initialize WebDriverWait with 10 seconds timeout
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }
    
    /**
     * Navigate to Dubizzle homepage
     */
    public void navigateToDubizzle() {
        driver.get("https://www.dubizzle.com.eg/en/");
        System.out.println("Navigated to Dubizzle homepage");
    }
    
    /** A setting from the environment, or null when it is missing. */
    public static String setting(String name) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? null : value;
    }

    /**
     * Log in with the test account in DUBIZZLE_EMAIL and DUBIZZLE_PASSWORD
     */
    public void login() {
        String email = setting("DUBIZZLE_EMAIL");
        String password = setting("DUBIZZLE_PASSWORD");
        if (email == null || password == null) {
            throw new IllegalStateException("Set DUBIZZLE_EMAIL and DUBIZZLE_PASSWORD to a test account");
        }

        // Click on the login button
        final WebElement loginButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[@id='body-wrapper']/div[1]/header/div[2]/div[3]/div/button/span")
        ));
        loginButton.click();
        System.out.println("Clicked on login button");

        // Click on login with email option
        final WebElement loginWithEmailButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[span[text()='Login with Email']]")
        ));
        loginWithEmailButton.click();
        System.out.println("Selected login with email option");

        // Enter email address
        final WebElement emailField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email")));
        emailField.sendKeys(email);
        System.out.println("Entered email address");

        // Enter password
        final WebElement passwordField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("password")));
        passwordField.sendKeys(password);
        System.out.println("Entered password");

        // Submit login form
        final WebElement submitButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//form[contains(@class, 'bad2b4e1')]//button[.//span[text()='Log in']]")
        ));
        submitButton.click();
        System.out.println("Submitted login form");

        // Wait for login process to complete
        WebDriverUtils.safeSleep(2000);
    }

    /**
     * Get the WebDriver instance
     * 
     * @return WebDriver instance
     */
    public WebDriver getDriver() {
        return driver;
    }
    
    /**
     * Get the WebDriverWait instance
     * 
     * @return WebDriverWait instance
     */
    public WebDriverWait getWait() {
        return wait;
    }
    
    /**
     * Close the browser
     */
    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }
}
