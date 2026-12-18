package Leafground.com;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class Button_Pages {

    WebDriver driver;
    static String url="https://leafground.com/button.xhtml";

    @BeforeMethod
    public void setUp()
    {
        // Setup ChromeDriver automatically
        WebDriverManager.chromedriver().setup();

        // Launch Chrome
        driver = new ChromeDriver();

        // Maximize browser
        driver.manage().window().maximize();

        // Open website
        driver.get(url);

        //Added Implicit Waits
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(50));

    }

    @Test
    public void Button_Pages() {

        //Click and Confirm title
        WebElement confirmtitle = driver.findElement(By.xpath("//button[@id=\'j_idt88:j_idt90\']/span"));
        confirmtitle.click();
        driver.navigate().back();

        String actualTitle = driver.getTitle();
        //String expectedTitle = "Button";
        System.out.println("Title of the Web Page: " + actualTitle);

        //Verify the textbox is Disabled
        WebElement disablebox = driver.findElement(By.xpath("//*[@id=\"j_idt88:j_idt92\"]"));
        boolean enable=disablebox.isEnabled();
        System.out.println("enable");

        //  height and width of this button

        WebElement buttonSize = driver.findElement(By.xpath("//*[@id='j_idt88:j_idt94']/span[2]"));
        Dimension size = buttonSize.getSize();
        System.out.println("Height: " + size.getHeight());
        System.out.println("Width: " + size.getWidth());

        // Find Position of Submit Button
        Point location = buttonSize.getLocation();
        System.out.println("X Position: " + location.getX());
        System.out.println("Y Position: " + location.getY());

        //Locate the Save button color
        WebElement colorButton  = driver.findElement(By.id("j_idt88:j_idt100"));

        // Mouse Hover
        Actions action = new Actions(driver);
        action.moveToElement(colorButton).perform();

        String color = colorButton.getCssValue("background-color");
        System.out.println("Button Color: " + color);

        // Print page title
        System.out.println("Title: " + driver.getTitle());

        String Currenturl=driver.getCurrentUrl();
        System.out.println("Current URL: " + Currenturl);

    }

        //Close browser
        @AfterMethod
        public void tearDown() {

            if(driver != null) {
                driver.quit();
            }
        }

    }



