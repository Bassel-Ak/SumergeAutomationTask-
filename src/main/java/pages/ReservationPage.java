package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object Model for Booking.com Final Reservation Page
 * Displays booking summary and hotel confirmation details
 */
public class ReservationPage {

    WebDriver driver;
    WebDriverWait wait;

    /**
     * Constructor - initializes driver and waits for reservation page to load
     * Ensures URL contains "book.html" before proceeding
     */
    public ReservationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(45));
        // Wait for reservation page to fully load
        wait.until(ExpectedConditions.urlContains("book.html"));
    }

    // Element locator - first h1 element contains hotel name
    By hotelNameDisplay = By.xpath("(//h1)[1]");

    /**
     * Retrieves the hotel name from the reservation confirmation page
     * Used for verification that correct hotel was selected
     * @return hotel name as displayed on reservation page
     */
    public String getHotelName(){
        return wait.until(ExpectedConditions.presenceOfElementLocated(hotelNameDisplay)).getText();
    }
}
