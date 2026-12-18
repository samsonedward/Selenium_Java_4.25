package Selenium_Locators;
import java.util.Set;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class WindowHandling {

    public static void main(String[] args) {

        WebDriver driver = new ChromeDriver();

        driver.get("https://the-internet.herokuapp.com/windows");

        String parentWindow =
                driver.getWindowHandle();

        driver.findElement(
                By.linkText("Click Here")).click();

        Set<String> windows =
                driver.getWindowHandles();

        for(String window : windows)
        {
            driver.switchTo().window(window);

            System.out.println("Title: "
                    + driver.getTitle());
        }

        driver.switchTo()
                .window(parentWindow);

        driver.quit();
    }
}
