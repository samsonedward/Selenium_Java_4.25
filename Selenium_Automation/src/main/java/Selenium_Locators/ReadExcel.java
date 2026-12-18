package Selenium_Locators;

import java.io.FileInputStream;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

public class ReadExcel {

    public static void main(String[] args)
            throws Exception {

        FileInputStream fis =
                new FileInputStream("TestData.xlsx");

        Workbook workbook =
                WorkbookFactory.create(fis);

        String username =
                workbook.getSheet("Login")
                        .getRow(1)
                        .getCell(0)
                        .getStringCellValue();

        String password =
                workbook.getSheet("Login")
                        .getRow(1)
                        .getCell(1)
                        .getStringCellValue();

        System.out.println(username);
        System.out.println(password);

        workbook.close();
    }
}