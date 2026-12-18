package Leafground.com;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class Waits_Pages {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final String URL = "https://leafground.com/waits.xhtml";

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get(URL);
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    @Test
    public void waitForElementVisibility() {
        driver.findElement(By.id("j_idt87:j_idt89")).click();

        WebElement revealedButton = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#j_idt87\\:hide button")));
        Assert.assertTrue(revealedButton.isDisplayed());
    }

    @Test
    public void waitForElementInvisibility() {
        By buttonToHide = By.id("j_idt87:j_idt93");
        Assert.assertTrue(driver.findElement(buttonToHide).isDisplayed());

        driver.findElement(By.id("j_idt87:j_idt92")).click();

        Assert.assertTrue(wait.until(
                ExpectedConditions.invisibilityOfElementLocated(buttonToHide)));
    }

    @Test
    public void waitForButtonClickability() {
        By firstButton = By.id("j_idt87:j_idt95");
        By secondButton = By.id("j_idt87:j_idt96");

        wait.until(ExpectedConditions.elementToBeClickable(firstButton)).click();
        WebElement clickableButton = wait.until(
                ExpectedConditions.elementToBeClickable(secondButton));
        Assert.assertTrue(clickableButton.isEnabled());
        clickableButton.click();
    }

    @Test
    public void waitForTextToChange() {
        By changingButton = By.id("j_idt87:j_idt99");
        String originalText = driver.findElement(changingButton).getText();

        driver.findElement(By.id("j_idt87:j_idt98")).click();

        wait.until(webDriver ->
                !webDriver.findElement(changingButton).getText().equals(originalText));
        Assert.assertNotEquals(driver.findElement(changingButton).getText(), originalText);
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
