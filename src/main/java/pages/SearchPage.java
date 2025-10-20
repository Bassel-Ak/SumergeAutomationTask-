package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;

/**
 * Page Object Model for Booking.com Search Page
 * Handles location search, date selection, and search submission
 */
public class SearchPage {

    WebDriver driver;
    WebDriverWait wait;

    // Constructor - initializes driver and wait
    public SearchPage(WebDriver driver){
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // Element locators
    By locationField = By.name("ss");
    By datesButton = By.cssSelector("[data-testid='searchbox-dates-container']");
    By searchButton = By.xpath("//button[@type='submit']");

    // Dynamically builds date locator based on provided date
    private By getDateLocator(String date){
        return By.cssSelector("[data-date='" + date + "']");
    }

    /**
     * Enters location in search box and waits for autocomplete dropdown
     * @param location - city or location name to search
     */
    public void enterLocation(String location){
        WebElement searchBox = wait.until(ExpectedConditions.elementToBeClickable(locationField));
        searchBox.clear();
        searchBox.sendKeys(location);

        // Wait for autocomplete dropdown to appear
        By autocompleteDropdown = By.cssSelector("[data-testid='autocomplete-results']");
        wait.until(ExpectedConditions.visibilityOfElementLocated(autocompleteDropdown));

        // Brief delay to ensure suggestions are fully loaded
        try {
            Thread.sleep(800);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Selects check-in and check-out dates from the calendar
     * @param checkInDate - check-in date in dd/MM/yyyy format
     * @param checkOutDate - check-out date in dd/MM/yyyy format
     */
    public void selectDates(String checkInDate, String checkOutDate) {
        try {
            // Open date picker
            driver.findElement(datesButton).click();

            // Convert dates from dd/MM/yyyy to yyyy-MM-dd format required by the calendar
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd/MM/yyyy");
            SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd");

            Date checkIn = inputFormat.parse(checkInDate);
            String formattedCheckIn = outputFormat.format(checkIn);

            Date checkOut = inputFormat.parse(checkOutDate);
            String formattedCheckOut = outputFormat.format(checkOut);

            // Click check-in and check-out dates
            driver.findElement(getDateLocator(formattedCheckIn)).click();
            driver.findElement(getDateLocator(formattedCheckOut)).click();
        } catch (Exception e) {
            throw new RuntimeException("Failed to select dates: " + e.getMessage(), e);
        }
    }

    /**
     * Clicks the search button to submit the search
     */
    public void clickSearch(){
        driver.findElement(searchButton).click();
    }

    /**
     * Handles popups like cookie consent and sign-in prompts (currently disabled)
     */
    private void handlePopups() {
        try {
            // Accept cookie consent banner if present
            WebElement acceptCookies = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(text(), 'Accept') or @id='onetrust-accept-btn-handler']")));
            acceptCookies.click();
        } catch (Exception e) {
            // No cookie banner found, continue
        }

        try {
            // Close sign-in popup if present
            WebElement closeSignIn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("[aria-label='Dismiss sign-in info.']")));
            closeSignIn.click();
        } catch (Exception e) {
            // No sign-in popup found, continue
        }
    }
}
