package Selenium_Locators;



import java.io.FileInputStream;

import org.apache.poi.ss.usermodel.*;

public class ExcelUtils {

    public static String getCellData(
            String filePath,
            String sheetName,
            int row,
            int column)
            throws Exception {

        FileInputStream fis =
                new FileInputStream(filePath);

        Workbook wb =
                WorkbookFactory.create(fis);

        String value =
                wb.getSheet(sheetName)
                        .getRow(row)
                        .getCell(column)
                        .getStringCellValue();

        wb.close();

        return value;
    }
}