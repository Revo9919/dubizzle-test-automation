package stepdefinitions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import org.dubizzel.utils.WebDriverManager;
import org.dubizzel.utils.WebDriverUtils;
import org.junit.Assert;
import org.junit.Assume;
import org.junit.AssumptionViolatedException;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public class RemoveFromWishlistSteps {
    private WebDriver driver;
    private WebDriverWait wait;
    private Actions actions;
    private WebDriverManager webDriverManager;
    private String propertyToRemoveTitle;
    
    @Before
    public void setup() {
        webDriverManager = CommonSteps.getWebDriverManager();
        driver = webDriverManager.getDriver();
        wait = webDriverManager.getWait();
        actions = new Actions(driver);
    }
    
    @When("the user navigates to the Favourites page")
    public void userNavigatesToFavouritesPage() {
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
            Assert.assertTrue("URL should contain '/myfavorites' when on Favourites page", 
                currentUrl.contains("/myfavorites"));
            System.out.println("Successfully navigated to Favourites page");
            
        } catch (Exception e) {
            Assert.fail("Failed to navigate to Favourites page: " + e.getMessage());
        }
    }
    
    @Then("the wishlist should contain saved properties")
    public void wishlistShouldContainSavedProperties() {
        try {
            System.out.println("Checking for properties in wishlist...");
            
            // Wait longer for property listings to load
            System.out.println("Waiting for wishlist items to fully load...");
            WebDriverUtils.safeSleep(5000);
            
            // Check if there are any properties in the wishlist
            List<WebElement> propertyItems = driver.findElements(By.xpath("//li[@aria-label='Listing']"));
            
            Assume.assumeFalse("The wishlist is empty, so there is nothing to remove", propertyItems.isEmpty());
            
            System.out.println("Found " + propertyItems.size() + " properties in the wishlist");
            
            // For verification later, store the title of the first property
            WebElement firstProperty = propertyItems.get(0);
            WebElement propertyTitle = firstProperty.findElement(By.cssSelector("div[aria-label='Title']"));
            propertyToRemoveTitle = propertyTitle.getText();
            System.out.println("First property title: " + propertyToRemoveTitle);
        } catch (AssumptionViolatedException e) {
            throw e;
        } catch (Exception e) {
            Assert.fail("Failed to verify properties in wishlist: " + e.getMessage());
        }
    }
    
    @When("the user removes the first property from the wishlist")
    public void userRemovesFirstPropertyFromWishlist() {
        try {
            // Get the list of properties again
            List<WebElement> propertyItems = driver.findElements(By.xpath("//li[@aria-label='Listing']"));
            
            
            // Get the first property in the list
            WebElement firstProperty = propertyItems.get(0);
            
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
            Assert.assertTrue("Property heart icon should be red when in the wishlist", 
                isInitiallyFavorited);
            
            // Click on the heart icon to remove from favorites
            actions.moveToElement(heartIcon).click().build().perform();
            System.out.println("Clicked on the heart icon to remove property from wishlist");
            
            // Wait longer for the removal to take effect
            System.out.println("Waiting for removal to take effect...");
            WebDriverUtils.safeSleep(3000);
        } catch (Exception e) {
            Assert.fail("Failed to remove property from wishlist: " + e.getMessage());
        }
    }
    
    @Then("the property should be removed from favorites")
    public void propertyShouldBeRemovedFromFavorites() {
        try {
            // Verify the property is removed or the heart icon turned grey
            boolean isRemoved = isPropertyRemoved(propertyToRemoveTitle);
            
            if (isRemoved) {
                System.out.println("Test passed: Property was successfully removed from wishlist");
            } else {
                // If the property is still visible, check if the heart icon is now grey
                List<WebElement> updatedProperties = driver.findElements(By.xpath("//li[@aria-label='Listing']"));
                if (!updatedProperties.isEmpty()) {
                    WebElement propertyElement = findPropertyByTitle(updatedProperties, propertyToRemoveTitle);
                    boolean heartIconRed = (propertyElement != null) && isHeartIconRed(propertyElement);
                    Assert.assertFalse("Property heart icon should not be red after removal from wishlist", 
                        heartIconRed);
                    System.out.println("Test passed: Property heart icon changed to grey");
                }
            }
        } catch (Exception e) {
            Assert.fail("Failed to verify property removal from wishlist: " + e.getMessage());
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
    
    @After
    public void tearDown() {
        // Let the CommonSteps class handle browser cleanup
        CommonSteps.closeBrowser();
    }
}
