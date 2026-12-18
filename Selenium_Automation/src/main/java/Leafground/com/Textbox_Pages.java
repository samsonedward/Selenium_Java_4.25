package Leafground.com;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import java.time.Duration;
import java.util.Calendar;

public class Textbox_Pages {

    WebDriver driver;
    static String url="https://leafground.com/input.xhtml";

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
    public static void main(String[] args) {

        // Setup ChromeDriver automatically
        WebDriverManager.chromedriver().setup();

        // Launch Chrome
        WebDriver driver = new ChromeDriver();

        // Maximize browser
        driver.manage().window().maximize();

        // Open website
        driver.get(url);

        //Added Implicit Waits
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(50));

        //Enter the WebElement from the Text
        WebElement entertext = driver.findElement(By.id("j_idt88:name"));
        entertext.sendKeys("Samson Edward");

        //Append the text and Clear
        WebElement append= driver.findElement(By.id("j_idt88:j_idt91"));
        append.clear();
        append.sendKeys("Mexico City");

        //Verify the textbox is Disabled
        WebElement disablebox = driver.findElement(By.xpath("//input[@id=\"j_idt88:j_idt93\"]"));
        boolean enable=disablebox.isEnabled();
        System.out.println("enable");

        //Clear the text
        WebElement cleartext = driver.findElement(By.xpath("//*[@id=\"j_idt88:j_idt95\"]"));
        cleartext.clear();

        //Retrieve the typed text
        WebElement Retrievetext = driver.findElement(By.id("j_idt88:j_idt97"));
        String placeholder = Retrievetext.getAttribute("value");
        System.out.println("Retrieved Text: " + placeholder);

        // Locate the input field
        WebElement nameField = driver.findElement(By.id("j_idt106:thisform:age"));
        nameField.sendKeys(Keys.ENTER);

        // Locate and retrieve the error message
        WebElement errorMsg = driver.findElement(By.xpath("//span[contains(@class,'ui-message-error-detail')]"));
        String actualMessage = errorMsg.getText();
        System.out.println(actualMessage);

        //Click and Confirm Label Position Changes
        WebElement label = driver.findElement(By.xpath("//label[@for='j_idt106:float-input']"));
        String beforeClass = label.getAttribute("class");
        driver.findElement(By.id("j_idt106:float-input")).click();

        // Retrieve label text
        String labelText = label.getText();
        System.out.println("Label Text: " + labelText);

        // Date Pick Calendar using Sendkeys
        WebElement Calendar=driver.findElement(By.id("j_idt106:j_idt116_input"));
        Calendar.sendKeys("12/05/2026");
        Calendar.sendKeys(Keys.TAB);
        //Calendar.sendKeys(Keys.ENTER);
        Calendar.click();

        String actualDate = Calendar.getAttribute("value");
        System.out.println(actualDate);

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
