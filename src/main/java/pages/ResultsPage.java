package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object Model for Booking.com Search Results Page
 * Handles hotel selection and scrolling through results
 */
public class ResultsPage {

    WebDriver driver;
    WebDriverWait wait;

    // Constructor - initializes driver and wait
    public ResultsPage(WebDriver driver){
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    /**
     * Dynamically builds XPath locator for a hotel's "See Availability" button
     * @param hotelName - exact name of the hotel as displayed on the page
     * @return By locator for the hotel's availability button
     */
    private By getSeeAvailabilityButton(String hotelName){
        return By.xpath("//div[@data-testid='title' and text()='" + hotelName + "']" +
                "/ancestor::div[contains(@data-testid, 'property-card')]" +
                "//a[@data-testid='availability-cta-btn']");
    }

    /**
     * Clicks on a specific hotel's "See Availability" button and switches to the new tab
     * Scrolls down the page if the hotel is not immediately visible
     * @param hotelName - exact name of the hotel to select
     */
    public void clickHotel(String hotelName){
        String originalWindow = driver.getWindowHandle();
        WebElement hotelElement = null;
        JavascriptExecutor js = (JavascriptExecutor) driver;
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));

        // Get initial page height
        Object lastHeightObj = js.executeScript("return document.body.scrollHeight");
        long lastHeight = lastHeightObj != null ? ((Number) lastHeightObj).longValue() : 0;

        // Scroll until hotel is found or bottom of page is reached
        while (hotelElement == null) {
            try {
                // Try to find and click the hotel
                hotelElement = shortWait.until(ExpectedConditions.elementToBeClickable(
                        getSeeAvailabilityButton(hotelName)));
            } catch (Exception e) {
                // Hotel not visible, scroll down
                js.executeScript("window.scrollBy(0, 800)");

                // Wait for lazy-loaded content to appear
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }

                // Check if page height changed (more content loaded)
                Object newHeightObj = js.executeScript("return document.body.scrollHeight");
                long newHeight = newHeightObj != null ? ((Number) newHeightObj).longValue() : 0;

                // If height hasn't changed, we've reached the bottom
                if (newHeight == lastHeight) {
                    throw new RuntimeException("Hotel not found on page: " + hotelName);
                }
                lastHeight = newHeight;
            }
        }

        // Click the hotel's availability button
        hotelElement.click();

        // Wait for new tab to open
        wait.until(driver -> driver.getWindowHandles().size() > 1);

        // Switch to the newly opened hotel details tab
        List<String> windowHandles = new ArrayList<>(driver.getWindowHandles());
        for(String window : windowHandles){
            if(!window.equals(originalWindow)) {
                driver.switchTo().window(window);
                break;
            }
        }

        // Wait for hotel page to fully load
        wait.until(ExpectedConditions.urlContains("/hotel"));
    }
}
