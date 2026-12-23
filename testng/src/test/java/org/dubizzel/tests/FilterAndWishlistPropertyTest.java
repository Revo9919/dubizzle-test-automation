package org.dubizzel.tests;

import org.dubizzel.utils.WebDriverManager;
import org.dubizzel.utils.WebDriverUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.util.List;

/**
 * TestNG test case for filtering and adding rental properties to wishlist on Dubizzle Egypt
 */
public class FilterAndWishlistPropertyTest {
    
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
        
        webDriverManager.navigateToDubizzle();
        webDriverManager.login();
    }
    
    @Test(priority = 1, description = "Navigate to Properties section", groups = {"property-search", "wishlist"})
    public void testNavigateToProperties() {
        try {
            // Click on properties link in the navigation menu
            final WebElement propertiesLink = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//*[@id='body-wrapper']/div[1]/header/div[1]/a[2]/div/span")
            ));
            propertiesLink.click();
            System.out.println("Navigated to Properties section");
    
            // Wait for the filter section to load
            WebElement filterSection = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//*[@id='body-wrapper']/div[1]/div[2]/div[1]/div/div/div/form/div/div[2]/div[1]/div/div/div[1]")
            ));
            
            // Assert that the filter section is displayed
            Assert.assertTrue(filterSection.isDisplayed(), "Properties filter section should be visible");
        } catch (Exception e) {
            Assert.fail("Navigation to Properties failed: " + e.getMessage());
        }
    }
    
    @Test(priority = 2, dependsOnMethods = "testNavigateToProperties", description = "Apply Rent filter to property search", groups = {"property-search"})
    public void testApplyRentFilter() {
        // Click on the property type dropdown
        final WebElement dropdownMenu = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[@id=\"body-wrapper\"]/div[1]/div[2]/div[1]/div/div/div/form/div/div[1]/div[1]/div/div/div/div[1]")
        ));
        dropdownMenu.click();
        System.out.println("Clicked on property type dropdown");

        // Wait for dropdown to open
        WebDriverUtils.safeSleep(1000);

        // Select Rent option
        final WebElement rentOption = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[text()='Rent']")
        ));
        rentOption.click();
        System.out.println("Selected 'Rent' option from dropdown");

        // Wait for filters to update
        WebDriverUtils.safeSleep(2000);

        // Click on Find button to apply filters
        final WebElement findButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[@id=\"body-wrapper\"]/div[1]/div[2]/div[1]/div/div/div/form/div/div[2]/div[4]/button")
        ));
        findButton.click();
        System.out.println("Clicked on Find button to apply filters");

        // Wait for search results to load
        WebDriverUtils.safeSleep(3000);
        
        // Verify results have loaded by checking for listings
        List<WebElement> propertyItems = driver.findElements(By.xpath("//li[@aria-label='Listing']"));
        Assert.assertFalse(propertyItems.isEmpty(), "Property listings should be displayed after applying rent filter");
    }
    
    @Test(priority = 3, dependsOnMethods = "testApplyRentFilter", description = "Search for properties and verify results contain rental information", groups = {"property-search"})
    public void testSearchAndVerifyResults() {
        System.out.println("Waiting for property listings to load...");
        
        try {
            // Wait for listing container to be present
            final By listingContainer = By.xpath("//li[@aria-label='Listing']");
            wait.until(ExpectedConditions.presenceOfElementLocated(listingContainer));
            System.out.println("Property listings loaded successfully");
            
            // Find all property listings
            List<WebElement> propertyItems = driver.findElements(By.xpath("//li[@aria-label='Listing']"));
            
            Assert.assertFalse(propertyItems.isEmpty(), "Property listings should not be empty");
            System.out.println("Found " + propertyItems.size() + " property listings");
            
            final WebElement firstProperty = propertyItems.get(0);
                
            // Find the invisible anchor element using the specific CSS selector
            WebElement clickTarget = firstProperty.findElement(By.cssSelector("div._70cdfb32 > a"));
            System.out.println("Found clickable link: " + clickTarget.getAttribute("href"));
                
            // Scroll the property card into view to ensure it's visible
            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", 
                firstProperty
            );
            WebDriverUtils.safeSleep(1000);
                
            // Use Actions API to click on the property listing
            actions.moveToElement(clickTarget).click().build().perform();
            System.out.println("Clicked on property listing using Actions API");
                
            // Wait for property details to load
            WebDriverUtils.safeSleep(3000);
                
            // Verify rental information is present
            final List<WebElement> rentalFrequencyElements = driver.findElements(
                By.xpath("//*[contains(text(), 'Rental Frequency') or contains(text(), 'Monthly') or contains(text(), '/month')]")
            );
                
            // Assert that rental information is displayed
            Assert.assertFalse(rentalFrequencyElements.isEmpty(), 
                "Rental information should be present in the property details");
            System.out.println("Apartment rent filter applied successfully - Rental information found");
            
        } catch (Exception e) {
            Assert.fail("Failed to process property listings: " + e.getMessage());
        }
    }
    
    @Test(priority = 4, dependsOnMethods = "testSearchAndVerifyResults", description = "Add property to favorites and verify it was added successfully", groups = {"wishlist"})
    public void testAddPropertyToFavorites() {
        try {
            System.out.println("Attempting to add property to favorites...");
            
            // Wait for the heart icon to be present
            WebElement favoriteIcon = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("div._7b645e0b div._948d9e0a")
            ));
            
            // Scroll to favorite icon to ensure it's visible
            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", 
                favoriteIcon
            );
            WebDriverUtils.safeSleep(1000);
            
            // Check the initial state before clicking
            boolean isInitiallyFavorited = isFavoriteIconSelected();
            
            // Click on the favorite icon to add to favorites
            actions.moveToElement(favoriteIcon).click().build().perform();
            System.out.println("Clicked on the favorite icon");
            
            // Wait for the state to change
            WebDriverUtils.safeSleep(2000);
            
            // Verify the property has been added to favorites
            boolean isFavorited = isFavoriteIconSelected();
            
            if (!isInitiallyFavorited) {
                Assert.assertTrue(isFavorited, "Property should be added to favorites after clicking heart icon");
                System.out.println("Success: Property was added to favorites - heart icon is now red");
            } else {
                System.out.println("Property was already in favorites before test");
            }
        } catch (Exception e) {
            Assert.fail("Failed to add property to favorites: " + e.getMessage());
        }
    }
    
    /**
     * Check if the favorite icon is in the selected (red) state
     * @return true if the favorite icon is selected, false otherwise
     */
    private boolean isFavoriteIconSelected() {
        try {
            // Look for the heart icon with the selected class
            List<WebElement> selectedHearts = driver.findElements(
                By.cssSelector("div._7b645e0b div._948d9e0a svg._02d86c02")
            );
            return !selectedHearts.isEmpty();
        } catch (Exception e) {
            System.err.println("Error checking favorite icon state: " + e.getMessage());
            return false;
        }
    }
    
    @AfterClass
    public void tearDown() {
        // Close the browser after all tests have completed
        if (webDriverManager != null) {
            webDriverManager.closeBrowser();
        }
    }
}
