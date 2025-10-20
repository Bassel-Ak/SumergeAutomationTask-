package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object Model for Booking.com Hotel Details Page
 * Handles room selection, bed preferences, and reservation details
 */
public class DetailsPage {

    WebDriver driver;
    WebDriverWait wait;

    // Constructor - initializes driver and wait with extended timeout for slow-loading elements
    public DetailsPage(WebDriver driver){
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(45));
    }

    // Element locators
    By noOfBedsRadioButton = By.xpath("//div[@class='rt-bed-type-select']//input[@type='radio' and @value='1']");
    By noOfRoomsDropDown = By.cssSelector("[data-testid='select-room-trigger']");
    By reserveButton = By.className("js-reservation-button");
    By checkInDateDisplay = By.xpath("//button[@data-testid='date-display-field-start']//span");
    By checkOutDateDisplay = By.xpath("//button[@data-testid='date-display-field-end']//span");

    /**
     * Selects bed preference if available (optional step)
     * Gracefully skips if bed selection is not offered for this room type
     */
    public void selectBedPreference() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            WebElement radioButton = shortWait.until(ExpectedConditions.elementToBeClickable(noOfBedsRadioButton));
            radioButton.click();
        } catch (Exception e) {
            // Bed preference not available for this hotel/room - continue without it
            System.out.println("Bed preference is not available, skipping...");
        }
    }

    /**
     * Selects the number of rooms to book from the dropdown
     * @param noOfRooms - number of rooms to reserve
     */
    public void selectNumberOfRooms(int noOfRooms){
        WebElement roomsDropdown = wait.until(ExpectedConditions.elementToBeClickable(noOfRoomsDropDown));
        Select select = new Select(roomsDropdown);
        select.selectByValue(String.valueOf(noOfRooms));
    }

    /**
     * Clicks the "Reserve" button to proceed to booking
     */
    public void clickReserve(){
        WebElement reservation = wait.until(ExpectedConditions.elementToBeClickable(reserveButton));
        reservation.click();
    }

    /**
     * Retrieves the displayed check-in date for verification
     * @return check-in date as displayed on the page
     */
    public String getCheckInDate(){
        return wait.until(ExpectedConditions.presenceOfElementLocated(checkInDateDisplay)).getText();
    }

    /**
     * Retrieves the displayed check-out date for verification
     * @return check-out date as displayed on the page
     */
    public String getCheckOutDate(){
        return wait.until(ExpectedConditions.presenceOfElementLocated(checkOutDateDisplay)).getText();
    }
}
