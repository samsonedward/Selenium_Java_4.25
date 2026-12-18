package Leafground.com;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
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

public class Frame_Pages {

    private WebDriver driver;
    private static final String URL = "https://leafground.com/frame.xhtml";

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.get(URL);
    }

    @Test
    public void clickButtonInsideFrame() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.switchTo().frame(driver.findElement(By.cssSelector("iframe[src='default.xhtml']")));
        WebElement regularFrameButton = driver.findElement(By.id("Click"));
        regularFrameButton.click();
        wait.until(ExpectedConditions.textToBe(
                By.id("Click"), "Hurray! You Clicked Me."));
        Assert.assertEquals(regularFrameButton.getText(), "Hurray! You Clicked Me.");
    }

    @Test
    public void countFramesOnPage() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(webDriver -> countFrames(webDriver) == 4);

        int frameCount = countFrames(driver);
        Assert.assertEquals(frameCount, 4, "Expected three page frames and one nested frame.");
        System.out.println("Total frames, including nested frames: " + frameCount);

        driver.switchTo().frame(driver.findElement(By.cssSelector("iframe[src='nested.xhtml']")));
        WebElement countFramesButton = driver.findElement(By.id("Click"));
        Assert.assertEquals(countFramesButton.getText(), "Count Frames");
        countFramesButton.click();
    }

    @Test
    public void clickButtonInsideNestedFrame() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.switchTo().frame(driver.findElement(By.cssSelector("iframe[src='page.xhtml']")));
        driver.switchTo().frame(driver.findElement(By.id("frame2")));
        WebElement nestedFrameButton = driver.findElement(By.id("Click"));
        nestedFrameButton.click();
        wait.until(ExpectedConditions.textToBe(
                By.id("Click"), "Hurray! You Clicked Me."));
        Assert.assertEquals(nestedFrameButton.getText(), "Hurray! You Clicked Me.");
    }

    private int countFrames(WebDriver webDriver) {
        Number frameCount = (Number) ((JavascriptExecutor) webDriver).executeScript(
                "function countFrames(doc) {" +
                        "  let count = 0;" +
                        "  for (const frame of doc.querySelectorAll('iframe')) {" +
                        "    count += 1;" +
                        "    if (frame.contentDocument) count += countFrames(frame.contentDocument);" +
                        "  }" +
                        "  return count;" +
                        "}" +
                        "return countFrames(document);");
        return frameCount.intValue();
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
