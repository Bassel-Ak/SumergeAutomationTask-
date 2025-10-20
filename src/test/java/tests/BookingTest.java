package tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.ReservationPage;
import pages.DetailsPage;
import pages.ResultsPage;
import pages.SearchPage;
import utils.ExcelReader;

/**
 * TestNG test class for Booking.com hotel reservation workflow
 * Covers search, selection, and booking confirmation with data-driven approach
 */
public class BookingTest {

    WebDriver driver;

    // Page Object instances
    SearchPage searchPage;
    ResultsPage resultsPage;
    DetailsPage detailsPage;
    ReservationPage reservationPage;

    /**
     * Setup method executed before each test
     * Initializes WebDriver with fallback browser support and navigates to Booking.com
     */
    @BeforeMethod
    public void setup(){
        driver = initializeDriver();
        driver.manage().window().maximize();
        driver.get("https://www.booking.com");
    }

    /**
     * Initializes WebDriver with fallback mechanism
     * Tries Chrome first, then Edge, then Firefox if previous browsers fail
     * @return initialized WebDriver instance
     * @throws RuntimeException if all browsers fail to initialize
     */
    private WebDriver initializeDriver() {
        String[] browsers = {"Chrome", "Edge", "Firefox"};
        WebDriver tempDriver = null;

        for (String browser : browsers) {
            try {
                switch (browser) {
                    case "Chrome":
                        tempDriver = new ChromeDriver();
                        break;
                    case "Edge":
                        tempDriver = new EdgeDriver();
                        break;
                    case "Firefox":
                        tempDriver = new FirefoxDriver();
                        break;
                    default:
                        continue; // Skip unknown browser names
                }
                System.out.println("Using " + browser + " browser");
                return tempDriver;
            } catch (Exception e) {
                System.out.println(browser + " failed, trying next...");
            }
        }

        throw new RuntimeException("All browsers failed to initialize!");
    }

    /**
     * Cleanup method executed after each test
     * Closes browser and quits WebDriver session
     */
    @AfterMethod
    public void tearDown(){
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Data provider that reads test data from Excel file
     * @return 2D array containing: location, check-in date, check-out date, hotel name
     * @throws Exception if Excel file cannot be read
     */
    @DataProvider
    public Object[][] getBookingData() throws Exception {
        String excelPath = "src/main/resources/BookingSheet.xlsx";
        ExcelReader excelReader = new ExcelReader();
        return excelReader.getExcelData(excelPath, 0);
    }

    /**
     * Main test method for hotel booking workflow
     * Steps: Search → Select Hotel → Verify Dates → Reserve → Verify Confirmation
     * @param location - destination city
     * @param checkInDate - check-in date in dd/MM/yyyy format
     * @param checkOutDate - check-out date in dd/MM/yyyy format
     * @param hotelName - exact name of hotel to book
     */
    @Test(dataProvider = "getBookingData")
    public void testHotelBooking(String location, String checkInDate, String checkOutDate, String hotelName) throws Exception {
        // Step 1: Search for hotel with specified location and dates
        searchPage = new SearchPage(driver);
        searchPage.enterLocation(location);
        searchPage.selectDates(checkInDate, checkOutDate);
        searchPage.clickSearch();
        System.out.println("Step 1 completed: Searching for hotel");

        // Step 2: Select hotel from search results
        resultsPage = new ResultsPage(driver);
        resultsPage.clickHotel(hotelName);
        System.out.println("Step 2 completed: Clicking on the chosen hotel");

        // Step 3: Verify dates and configure room details
        detailsPage = new DetailsPage(driver);
        String actualCheckInDate = detailsPage.getCheckInDate();
        String actualCheckOutDate = detailsPage.getCheckOutDate();
        String expectedCheckIn = formatDate(checkInDate);
        String expectedCheckOut = formatDate(checkOutDate);

        // Assert dates match expected values
        Assert.assertTrue(actualCheckInDate.contains(expectedCheckIn),
                "Check-in date mismatch! Expected: " + expectedCheckIn + ", Found: " + actualCheckInDate);
        Assert.assertTrue(actualCheckOutDate.contains(expectedCheckOut),
                "Check-out date mismatch! Expected: " + expectedCheckOut + ", Found: " + actualCheckOutDate);

        detailsPage.selectNumberOfRooms(1);
        detailsPage.selectBedPreference();
        detailsPage.clickReserve();
        System.out.println("Step 3 completed: Reservation done");

        // Step 4: Verify hotel name on final reservation page
        reservationPage = new ReservationPage(driver);
        String actualHotelName = reservationPage.getHotelName();
        Assert.assertTrue(actualHotelName.contains(hotelName),
                "Hotel name mismatch! Expected: " + hotelName + ", Found: " + actualHotelName);

        System.out.println("Step 4 completed: Checking the title on the reservation page");
    }

    /**
     * Converts date from dd/MM/yyyy to "Mon d" format for assertion
     * Example: "01/11/2025" → "Nov 1"
     * @param dateStr - date in dd/MM/yyyy format
     * @return formatted date string
     */
    private String formatDate(String dateStr) {
        String[] parts = dateStr.split("/");
        int day = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);

        String[] months = {"", "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

        return months[month] + " " + day;
    }
}
