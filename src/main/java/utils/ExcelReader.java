package utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;

/**
 * Utility class for reading test data from Excel files
 * Uses Apache POI library to parse .xlsx files
 **/
public class ExcelReader {

    /**
     * Reads all data from an Excel sheet and returns it as a 2D array
     * Skips the header row (row 0) and returns only data rows
     *
     * @param filePath - full path to the Excel file (.xlsx)
     * @param sheetIndex - zero-based index of the sheet to read (0 = first sheet)
     * @return 2D Object array suitable for TestNG DataProvider
     * @throws Exception if file cannot be read or parsed
     */
    public Object[][] getExcelData(String filePath, int sheetIndex) throws Exception {
        // Open Excel file as input stream
        FileInputStream fis = new FileInputStream(new File(filePath));

        // Load workbook from file
        XSSFWorkbook workbook = new XSSFWorkbook(fis);

        // Get the specified sheet by index
        XSSFSheet sheet = workbook.getSheetAt(sheetIndex);

        // Calculate dimensions (skip header row, hence totalRows not totalRows+1)
        int totalRows = sheet.getLastRowNum(); // Last row index (0-based)
        int totalColumns = sheet.getRow(0).getLastCellNum(); // Number of columns

        // Initialize data array for test data (excluding header)
        Object[][] data = new Object[totalRows][totalColumns];

        // Loop through data rows (start from row 1, skip header at row 0)
        for (int i = 1; i <= totalRows; i++) {
            Row row = sheet.getRow(i);

            // Skip null rows
            if (row == null)
                continue;

            // Loop through all columns in the row
            for (int j = 0; j < totalColumns; j++) {
                Cell cell = row.getCell(j);

                // Skip null cells
                if (cell == null)
                    continue;

                // Read cell value as string and store in array
                String cellValue = cell.getStringCellValue();
                data[i - 1][j] = cellValue; // i-1 because array is 0-based, Excel row is 1-based
            }
        }

        // Clean up resources
        workbook.close();
        fis.close();

        return data;
    }
}
