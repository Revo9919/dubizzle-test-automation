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

import java.util.List;

/**
 * TestNG test case for removing a property from the wishlist on Dubizzle Egypt
 * Test Case ID: TC_PROP_002
 */
public class RemoveWishlistPropertyTest {
    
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
        
        // Navigate to Dubizzle and login
        webDriverManager.navigateToDubizzle();
        webDriverManager.login();
    }
    
    @Test(priority = 1, description = "Navigate to Favourites & Saved searches page", groups = {"wishlist"})
    public void testNavigateToFavourites() {
        try {
            System.out.println("Navigating to Favourites & Saved searches page...");
            
            // Click on user menu to expand it
            final WebElement userMenu = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("div._948d9e0a.d7bc9e6a.b2e0090c._371e9918")
            ));
            userMenu.click();
            System.out.println("Clicked on user menu");
            
            // Wait for the dropdown menu to appear
            WebDriverUtils.safeSleep(1000);
            
            // Click on Favourites & Saved searches link
            final WebElement favouritesLink = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[@href='/en/myfavorites']")
            ));
            favouritesLink.click();
            System.out.println("Clicked on Favourites & Saved searches");
            
            // Wait longer for the favourites page to load completely
            System.out.println("Waiting for favourites page to load completely...");
            WebDriverUtils.safeSleep(5000); 
            
            // Verify we're on the favourites page by checking the URL
            String currentUrl = driver.getCurrentUrl();
            Assert.assertTrue(currentUrl.contains("/myfavorites"), 
                "URL should contain '/myfavorites' when on Favourites page");
            System.out.println("Successfully navigated to Favourites page");
            
        } catch (Exception e) {
            Assert.fail("Failed to navigate to Favourites page: " + e.getMessage());
        }
    }
    
    @Test(priority = 2, dependsOnMethods = "testNavigateToFavourites", description = "Remove a property from wishlist and verify the removal", groups = {"wishlist"})
    public void testRemovePropertyFromWishlist() {
        try {
            System.out.println("Checking for properties in wishlist...");
            
            // Wait longer for property listings to load
            System.out.println("Waiting for wishlist items to fully load...");
            WebDriverUtils.safeSleep(5000);
            
            // Check if there are any properties in the wishlist
            List<WebElement> propertyItems = driver.findElements(By.xpath("//li[@aria-label='Listing']"));
            
            // Skip test if no properties in wishlist
            if (propertyItems.isEmpty()) {
                throw new SkipException("The wishlist is empty, so there is nothing to remove");
            }
            
            System.out.println("Found " + propertyItems.size() + " properties in the wishlist");
            Assert.assertTrue(propertyItems.size() > 0, "There should be at least one property in the wishlist");
            
            // Get the first property in the list
            WebElement firstProperty = propertyItems.get(0);
            
            // Find property title for verification purposes
            WebElement propertyTitle = firstProperty.findElement(By.cssSelector("div[aria-label='Title']"));
            String titleText = propertyTitle.getText();
            System.out.println("Property to remove: " + titleText);
            
            // Scroll the property into view
            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", 
                firstProperty
            );
            WebDriverUtils.safeSleep(1500);
            
            // Find the heart icon (should be red/selected since we're in the favourites)
            WebElement heartIcon = firstProperty.findElement(
                By.cssSelector("div._948d9e0a.e7a79465 svg.b3869ec5._02d86c02")
            );
            
            // Verify the heart icon is red/selected before clicking
            boolean isInitiallyFavorited = isHeartIconRed(firstProperty);
            Assert.assertTrue(isInitiallyFavorited, 
                "Property heart icon should be red when in the wishlist");
            
            // Click on the heart icon to remove from favorites
            actions.moveToElement(heartIcon).click().build().perform();
            System.out.println("Clicked on the heart icon to remove property from wishlist");
            
            // Wait longer for the removal to take effect
            System.out.println("Waiting for removal to take effect...");
            WebDriverUtils.safeSleep(3000);
            
            // Verify the property is removed or the heart icon turned grey
            boolean isRemoved = isPropertyRemoved(titleText);
            
            if (isRemoved) {
                System.out.println("Test passed: Property was successfully removed from wishlist");
            } else {
                // If the property is still visible, check if the heart icon is now grey
                List<WebElement> updatedProperties = driver.findElements(By.xpath("//li[@aria-label='Listing']"));
                if (!updatedProperties.isEmpty()) {
                    WebElement propertyElement = findPropertyByTitle(updatedProperties, titleText);
                    boolean heartIconRed = (propertyElement != null) && isHeartIconRed(propertyElement);
                    Assert.assertFalse(heartIconRed, 
                        "Property heart icon should not be red after removal from wishlist");
                    System.out.println("Test passed: Property heart icon changed to grey");
                }
            }
            
        } catch (SkipException e) {
            throw e;
        } catch (Exception e) {
            Assert.fail("Failed to remove property from wishlist: " + e.getMessage());
        }
    }
    
    /**
     * Check if a property has been removed from the list
     * 
     * @param propertyTitle The title of the property to check
     * @return true if the property is no longer in the list, false otherwise
     */
    private boolean isPropertyRemoved(String propertyTitle) {
        // Give some time for the page to update after removal
        WebDriverUtils.safeSleep(2000);
        
        List<WebElement> currentProperties = driver.findElements(By.xpath("//li[@aria-label='Listing']"));
        
        // Check if total count decreased or the property with same title is gone
        if (currentProperties.isEmpty()) {
            return true;
        }
        
        return findPropertyByTitle(currentProperties, propertyTitle) == null;
    }
    
    /**
     * Find a property in the list by its title
     * 
     * @param properties List of property elements
     * @param title Title to search for
     * @return The matching WebElement or null if not found
     */
    private WebElement findPropertyByTitle(List<WebElement> properties, String title) {
        for (WebElement property : properties) {
            try {
                WebElement propertyTitle = property.findElement(By.cssSelector("div[aria-label='Title']"));
                if (propertyTitle.getText().equals(title)) {
                    return property;
                }
            } catch (Exception e) {
                // Skip this property if title element not found
            }
        }
        return null;
    }
    
    /**
     * Check if the heart icon is red (selected)
     * 
     * @param propertyElement The property element to check
     * @return true if the heart icon is red, false otherwise
     */
    private boolean isHeartIconRed(WebElement propertyElement) {
        try {
            // Look for the heart icon with the selected class
            List<WebElement> redHearts = propertyElement.findElements(
                By.cssSelector("svg.b3869ec5._02d86c02")
            );
            return !redHearts.isEmpty();
        } catch (Exception e) {
            System.err.println("Error checking heart icon state: " + e.getMessage());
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
