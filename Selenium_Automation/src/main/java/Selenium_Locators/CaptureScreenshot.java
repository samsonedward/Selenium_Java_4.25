package Selenium_Locators;

import java.io.File;
import java.io.IOException;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class CaptureScreenshot {

    public static void main(String[] args) throws IOException {

        WebDriver driver = new ChromeDriver();
        driver.get("https://www.google.com");
        File src =((TakesScreenshot)driver).getScreenshotAs(OutputType.FILE);

        File dest = new File("screenshot.jpeg");
        FileUtils.copyFile(src, dest);
        System.out.println("Screenshot Captured");
        driver.quit();
    }
}
