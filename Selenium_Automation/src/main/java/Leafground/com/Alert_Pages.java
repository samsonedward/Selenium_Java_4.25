package Leafground.com;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.Alert;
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

public class Alert_Pages {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final String URL = "https://leafground.com/alert.xhtml";

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get(URL);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Test
    public void handleSimpleAlert() {
        driver.findElement(By.id("j_idt88:j_idt91")).click();

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        Assert.assertEquals(alert.getText(), "I am simple alert.");
        alert.accept();

        Assert.assertEquals(
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("simple_result"))).getText(),
                "You have successfully clicked an alert");
    }

    @Test
    public void acceptConfirmAlert() {
        driver.findElement(By.id("j_idt88:j_idt93")).click();

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        Assert.assertEquals(alert.getText(), "Did you call me?");
        alert.accept();

        Assert.assertEquals(
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("result"))).getText(),
                "User Clicked : OK");
    }

    @Test
    public void cancelConfirmAlert() {
        driver.findElement(By.id("j_idt88:j_idt93")).click();
        wait.until(ExpectedConditions.alertIsPresent()).dismiss();

        Assert.assertEquals(
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("result"))).getText(),
                "User Clicked : Cancel");
    }

    @Test
    public void enterTextInPromptAlert() {
        driver.findElement(By.id("j_idt88:j_idt104")).click();

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        Assert.assertEquals(alert.getText(), "Type your name and click OK");
        alert.sendKeys("Samson Edward");
        alert.accept();

        Assert.assertEquals(
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("confirm_result"))).getText(),
                "User entered name as: Samson Edward");
    }

    @Test
    public void cancelPromptAlert() {
        driver.findElement(By.id("j_idt88:j_idt104")).click();
        wait.until(ExpectedConditions.alertIsPresent()).dismiss();

        Assert.assertEquals(
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("confirm_result"))).getText(),
                "User cancelled the prompt.");
    }

    @Test
    public void handleSweetSimpleDialog() {
        driver.findElement(By.id("j_idt88:j_idt95")).click();

        By dialog = By.id("j_idt88:j_idt96");
        Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(dialog)).isDisplayed());
        Assert.assertEquals(driver.findElement(By.id("j_idt88:j_idt96_title")).getText(), "Dialog");
        driver.findElement(By.id("j_idt88:j_idt98")).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(dialog));
    }

    @Test
    public void handleSweetModalDialog() {
        driver.findElement(By.id("j_idt88:j_idt100")).click();

        By dialog = By.id("j_idt88:j_idt101");
        Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(dialog)).isDisplayed());
        Assert.assertEquals(
                driver.findElement(By.id("j_idt88:j_idt101_title")).getText(),
                "Modal Dialog (Sweet Alert)");
        driver.findElement(By.xpath("//*[@id='j_idt88:j_idt101']//a[@aria-label='Close']")).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(dialog));
    }

    @Test
    public void acceptSweetConfirmation() {
        driver.findElement(By.id("j_idt88:j_idt106")).click();

        By dialog = By.id("j_idt88:j_idt107");
        Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(dialog)).isDisplayed());
        Assert.assertEquals(
                driver.findElement(By.cssSelector("#j_idt88\\:j_idt107 .ui-confirm-dialog-message")).getText(),
                "Are you sure you want to proceed?");
        driver.findElement(By.id("j_idt88:j_idt108")).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(dialog));
    }

    @Test
    public void rejectSweetConfirmation() {
        driver.findElement(By.id("j_idt88:j_idt106")).click();

        By dialog = By.id("j_idt88:j_idt107");
        wait.until(ExpectedConditions.visibilityOfElementLocated(dialog));
        driver.findElement(By.id("j_idt88:j_idt109")).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(dialog));
    }

    @Test
    public void maximizeAndMinimizeDialog() {
        driver.findElement(By.id("j_idt88:j_idt111")).click();

        By dialog = By.id("j_idt88:j_idt112");
        WebElement dialogElement = wait.until(ExpectedConditions.visibilityOfElementLocated(dialog));
        Assert.assertEquals(driver.findElement(By.id("j_idt88:j_idt112_title")).getText(), "Min and Max");

        dialogElement.findElement(By.cssSelector(".ui-dialog-titlebar-maximize")).click();
        wait.until(ExpectedConditions.attributeContains(dialog, "class", "ui-dialog-maximized"));

        dialogElement.findElement(By.cssSelector(".ui-dialog-titlebar-minimize")).click();
        wait.until(ExpectedConditions.attributeContains(dialog, "class", "ui-dialog-minimized"));

        driver.findElement(By.xpath("//*[@id='j_idt88:j_idt112']//a[@aria-label='Close']")).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(dialog));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
