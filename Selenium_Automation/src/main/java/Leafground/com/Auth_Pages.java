package Leafground.com;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.net.URI;
import java.time.Duration;

public class Auth_Pages {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final String URL = "https://leafground.com/auth.xhtml";
    private static final String AUTHENTICATED_MESSAGE = "Your authentication is successful";

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get(URL);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @Test
    public void openBasicAuthWindowAndAuthenticate() {
        Assert.assertTrue(driver.getPageSource().contains("Username: admin"));
        Assert.assertTrue(driver.getPageSource().contains("Password: testleaf"));

        Assert.assertTrue(driver.findElement(By.id("j_idt88:j_idt90")).isDisplayed());
        URI authenticatedUri = URI.create(
                "http://admin:testleaf@leafground.com:8090/login");

        String primaryWindow = driver.getWindowHandle();
        driver.switchTo().newWindow(WindowType.TAB);
        driver.get(authenticatedUri.toASCIIString());

        wait.until(webDriver -> webDriver.getPageSource().contains(AUTHENTICATED_MESSAGE));
        Assert.assertNotEquals(driver.getWindowHandle(), primaryWindow);
        Assert.assertEquals(driver.getPageSource().trim(), AUTHENTICATED_MESSAGE);
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
