## Test Data Source
Test data is read from: **src/main/resources/BookingSheet.xlsx**

Sheet name: **BookingTest.xlsx** (Sheet index: 0)

**Excel Sheet Contents:**

The Excel file contains the following test data (Sheet: "Sheet1", Index: 0):

| Location   | Check-In Date | Check-Out Date | Hotel Name              |
|------------|---------------|----------------|-------------------------|
| Alexandria | 01/11/2025    | 14/11/2025     | Tolip Hotel Alexandria  |

**Column Descriptions:**
- **Location**: Destination city for hotel search
- **Check-In Date**: Check-in date in `dd/MM/yyyy` format
- **Check-Out Date**: Check-out date in `dd/MM/yyyy` format
- **Hotel Name**: Exact name of the hotel to select from search results

**Note:** Multiple test data rows can be added to test different scenarios. The DataProvider will execute the test for each row in the Excel sheet.


## Key Features & Design Decisions

### 1. **Page Object Model (POM)**
- Clean separation of concerns
- Reusable page components
- Easy maintenance and scalability

### 2. **Multi-Browser Fallback**
Since browser preference was not specified in requirements, the framework implements automatic fallback:
- **Chrome** (first priority)
- **Edge** (if Chrome fails)
- **Firefox** (if Edge fails)

This ensures maximum compatibility across different environments.

### 3. **Infinite Scroll Handling**
Booking.com uses infinite scrolling instead of traditional pagination. The framework handles this by:
- Scrolling incrementally (800px per scroll)
- Waiting 1 second for lazy-loaded content
- Detecting page bottom by comparing scroll heights
- Throwing exception if hotel not found after reaching bottom

### 4. **Date Handling**
**Note on Date Adjustment:**
The requirements specified check-in/check-out dates as **1-14 November 2024**. However, Booking.com does not allow past dates.

**Current Implementation:**
- Dates adjusted to **November 2025** (same day/month, updated year)

**Future Enhancement Suggestion:**
If Excel dates are in the past, dynamically calculate:
- Check-in: `Today + 4 days`
- Check-out: `Check-in + 14 days`

### 5. **Popup & Cookie Handling**
A `handlePopups()` method is implemented in `SearchPage.java` but **intentionally disabled** because:
- Popups did not interfere with test execution
- Waiting for popups added unnecessary ~3-5 seconds to test duration
- Test flow worked reliably without explicit handling

The method is kept in code for future reference if needed on different environments.

### 6. **Autocomplete Dropdown Stabilization**
To prevent sporadic selection of wrong cities (e.g., Cairo instead of Alexandria):
- Waits for autocomplete dropdown to appear
- Adds 800ms delay to ensure suggestions fully load
- Prevents race conditions between typing and dropdown population

### 7. **Optional Bed Preference Selection**
Not all hotels offer bed type selection. The framework:
- Attempts to select bed preference with a 5-second timeout
- Gracefully skips if unavailable
- Continues test without failure

### 8. **Explicit Waits Throughout**
All interactions use WebDriverWait with appropriate timeouts:
- **Standard wait:** 15 seconds
- **Details page:** 45 seconds (slower loading)
- **Short waits:** 3-5 seconds for optional elements

## Performance
**Average Test Execution Time:** ~45-50 seconds

*Measured on my personal machine with stable internet connection*

## Stress test
This testing script has been run **40 consecutive times** to ensure absence of errors or unhandled scenarios

## Test Coverage
- Location search with autocomplete
- Date selection from calendar picker
- Hotel search with scrolling through results
- Room and bed preference selection
- Date verification on details page
- Hotel name verification on reservation page

## Known Limitations
1. Dates must be in the future (Booking.com validation)
2. Network latency may affect execution time