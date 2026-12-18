package Selenium_Locators;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

public class WebTables {

    public static void main(String[] args) {

        WebDriver driver = new ChromeDriver();

        driver.get("https://the-internet.herokuapp.com/tables");

        List<WebElement> rows =
                driver.findElements(By.xpath("//table[@id='table1']/tbody/tr"));

        System.out.println("Total Rows: "
                + rows.size());

        for(WebElement row : rows)
        {
            System.out.println(row.getText());
        }

        driver.quit();
    }
}
