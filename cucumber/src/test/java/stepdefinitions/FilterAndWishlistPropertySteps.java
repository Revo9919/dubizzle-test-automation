package stepdefinitions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import org.dubizzel.utils.WebDriverManager;
import org.dubizzel.utils.WebDriverUtils;
import org.junit.Assert;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public class FilterAndWishlistPropertySteps {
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
    
    @When("the user navigates to the Properties section")
    public void userNavigatesToPropertiesSection() {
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
            Assert.assertTrue("Properties filter section should be visible", filterSection.isDisplayed());
        } catch (Exception e) {
            Assert.fail("Navigation to Properties failed: " + e.getMessage());
        }
    }
    
    @When("the user selects {string} from the property type dropdown")
    public void userSelectsPropertyType(String propertyType) {
        // Click on the property type dropdown
        final WebElement dropdownMenu = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[@id=\"body-wrapper\"]/div[1]/div[2]/div[1]/div/div/div/form/div/div[1]/div[1]/div/div/div/div[1]")
        ));
        dropdownMenu.click();
        System.out.println("Clicked on property type dropdown");

        // Wait for dropdown to open
        WebDriverUtils.safeSleep(1000);

        // Select specified option
        final WebElement option = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[text()='" + propertyType + "']")
        ));
        option.click();
        System.out.println("Selected '" + propertyType + "' option from dropdown");

        // Wait for filters to update
        WebDriverUtils.safeSleep(2000);
    }
    
    @When("the user clicks the Find button")
    public void userClicksFindButton() {
        // Click on Find button to apply filters
        final WebElement findButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[@id=\"body-wrapper\"]/div[1]/div[2]/div[1]/div/div/div/form/div/div[2]/div[4]/button")
        ));
        findButton.click();
        System.out.println("Clicked on Find button to apply filters");

        // Wait for search results to load
        WebDriverUtils.safeSleep(3000);
    }
    
    @Then("rental property listings should be displayed")
    public void rentalPropertyListingsShouldBeDisplayed() {
        // Verify results have loaded by checking for listings
        List<WebElement> propertyItems = driver.findElements(By.xpath("//li[@aria-label='Listing']"));
        Assert.assertFalse("Property listings should be displayed after applying rent filter", propertyItems.isEmpty());
        System.out.println("Found " + propertyItems.size() + " property listings");
    }
    
    @When("the user clicks on the first property listing")
    public void userClicksOnFirstPropertyListing() {
        try {
            System.out.println("Attempting to click on the first property listing...");
            
            // Wait for listing container to be present
            final By listingContainer = By.xpath("//li[@aria-label='Listing']");
            wait.until(ExpectedConditions.presenceOfElementLocated(listingContainer));
            
            // Find all property listings
            List<WebElement> propertyItems = driver.findElements(By.xpath("//li[@aria-label='Listing']"));
            Assert.assertFalse("Property listings should not be empty", propertyItems.isEmpty());
            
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
            System.out.println("Clicked on property listing");
            
            // Wait for property details to load
            WebDriverUtils.safeSleep(3000);
        } catch (Exception e) {
            Assert.fail("Failed to click on the first property: " + e.getMessage());
        }
    }
    
    @Then("the property details should display rental information")
    public void propertyDetailsShouldDisplayRentalInformation() {
        // Verify rental information is present
        final List<WebElement> rentalFrequencyElements = driver.findElements(
            By.xpath("//*[contains(text(), 'Rental Frequency') or contains(text(), 'Monthly') or contains(text(), '/month')]")
        );
        
        // Assert that rental information is displayed
        Assert.assertFalse("Rental information should be present in the property details", rentalFrequencyElements.isEmpty());
        System.out.println("Rental information found in property details");
    }
    
    @When("the user adds the property to favorites")
    public void userAddsPropertyToFavorites() {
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
            
            // Click on the favorite icon to add to favorites
            actions.moveToElement(favoriteIcon).click().build().perform();
            System.out.println("Clicked on the favorite icon");
            
            // Wait for the state to change
            WebDriverUtils.safeSleep(2000);
        } catch (Exception e) {
            Assert.fail("Failed to add property to favorites: " + e.getMessage());
        }
    }
    
    @Then("the property should be marked as favorited")
    public void propertyShouldBeMarkedAsFavorited() {
        try {
            // Look for the heart icon with the selected class
            List<WebElement> selectedHearts = driver.findElements(
                By.cssSelector("div._7b645e0b div._948d9e0a svg._02d86c02")
            );
            Assert.assertFalse("Heart icon should be marked as selected (red)", selectedHearts.isEmpty());
            System.out.println("Property was successfully added to favorites - heart icon is now red");
        } catch (Exception e) {
            Assert.fail("Error checking favorite icon state: " + e.getMessage());
        }
    }
    
    @After
    public void tearDown() {
        // Let the CommonSteps class handle browser cleanup
        CommonSteps.closeBrowser();
    }
}
