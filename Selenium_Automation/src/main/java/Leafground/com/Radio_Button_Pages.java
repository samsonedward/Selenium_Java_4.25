package Leafground.com;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class Radio_Button_Pages {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final String URL = "https://leafground.com/radio.xhtml";

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get(URL);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @Test
    public void selectFavoriteBrowser() {
        selectRadio("j_idt87:console1:1");

        Assert.assertTrue(driver.findElement(By.id("j_idt87:console1:1")).isSelected());
        Assert.assertFalse(driver.findElement(By.id("j_idt87:console1:0")).isSelected());
    }

    @Test
    public void changeCityRadioSelection() {
        selectRadio("j_idt87:city2:0");
        Assert.assertTrue(driver.findElement(By.id("j_idt87:city2:0")).isSelected());

        selectRadio("j_idt87:city2:1");
        Assert.assertTrue(driver.findElement(By.id("j_idt87:city2:1")).isSelected());
        Assert.assertFalse(driver.findElement(By.id("j_idt87:city2:0")).isSelected());
    }

    @Test
    public void verifyDefaultBrowserAndChangeSelection() {
        By defaultBrowser = By.id("j_idt87:console2:2");
        Assert.assertTrue(driver.findElement(defaultBrowser).isSelected(),
                "Safari should be selected by default.");

        selectRadio("j_idt87:console2:0");

        Assert.assertTrue(driver.findElement(By.id("j_idt87:console2:0")).isSelected());
        Assert.assertFalse(driver.findElement(defaultBrowser).isSelected());
    }

    @Test
    public void selectAgeGroupOnlyWhenNotSelected() {
        By defaultAgeGroup = By.id("j_idt87:age:1");
        By targetAgeGroup = By.id("j_idt87:age:2");

        Assert.assertTrue(driver.findElement(defaultAgeGroup).isSelected(),
                "The 21-40 Years option should be selected by default.");

        if (!driver.findElement(targetAgeGroup).isSelected()) {
            selectRadio("j_idt87:age:2");
        }

        Assert.assertTrue(driver.findElement(targetAgeGroup).isSelected());
        Assert.assertFalse(driver.findElement(defaultAgeGroup).isSelected());
    }

    private void selectRadio(String id) {
        driver.findElement(By.xpath("//label[@for='" + id + "']")).click();
        wait.until(ExpectedConditions.elementSelectionStateToBe(By.id(id), true));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
