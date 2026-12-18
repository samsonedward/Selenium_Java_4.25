package Leafground.com;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class Drag_Pages {

    private WebDriver driver;
    private WebDriverWait wait;
    private Actions actions;
    private static final String URL = "https://leafground.com/drag.xhtml";

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get(URL);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        actions = new Actions(driver);
    }

    @Test
    public void dragPanelWithinContainer() {
        WebElement panel = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("form:conpnl")));
        Point originalPosition = panel.getLocation();

        actions.clickAndHold(panel).moveByOffset(30, 20).release().perform();

        wait.until(webDriver -> !panel.getLocation().equals(originalPosition));
        Assert.assertNotEquals(panel.getLocation(), originalPosition);
    }

    @Test
    public void reorderTableColumns() {
        List<WebElement> headers = driver.findElements(
                By.cssSelector("#form\\:j_idt94 thead th"));
        Assert.assertEquals(headers.size(), 3);
        String firstHeaderBefore = headers.get(0).getText();
        String secondHeaderBefore = headers.get(1).getText();

        dragWithPause(headers.get(0), headers.get(1));

        wait.until(webDriver -> {
            List<WebElement> updatedHeaders = webDriver.findElements(
                    By.cssSelector("#form\\:j_idt94 thead th"));
            return !updatedHeaders.get(0).getText().equals(firstHeaderBefore)
                    || !updatedHeaders.get(1).getText().equals(secondHeaderBefore);
        });
        List<WebElement> updatedHeaders = driver.findElements(
                By.cssSelector("#form\\:j_idt94 thead th"));
        Assert.assertNotEquals(updatedHeaders.get(0).getText(), firstHeaderBefore);
    }

    @Test
    public void resizeImage() {
        WebElement image = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("form:logo")));
        int originalWidth = image.getSize().getWidth();

        int rightEdgeOffset = image.getSize().getWidth() / 2 - 4;
        int bottomEdgeOffset = image.getSize().getHeight() / 2 - 4;
        actions.moveToElement(image, rightEdgeOffset, bottomEdgeOffset)
                .pause(Duration.ofMillis(700))
                .clickAndHold()
                .pause(Duration.ofMillis(300))
                .moveByOffset(10, 8)
                .pause(Duration.ofMillis(150))
                .moveByOffset(10, 8)
                .pause(Duration.ofMillis(150))
                .moveByOffset(10, 7)
                .pause(Duration.ofMillis(150))
                .moveByOffset(10, 7)
                .pause(Duration.ofMillis(500))
                .release()
                .perform();

        wait.until(webDriver -> image.getSize().getWidth() != originalWidth);
        Assert.assertNotEquals(image.getSize().getWidth(), originalWidth);
    }

    @Test
    public void dragItemToDropTarget() {
        WebElement draggable = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("form:drag")));
        WebElement dropTarget = driver.findElement(By.id("form:drop"));

        actions.dragAndDrop(draggable, dropTarget).perform();

        Assert.assertTrue(wait.until(ExpectedConditions.textToBePresentInElement(
                dropTarget.findElement(By.tagName("p")), "Dropped!")));
    }

    @Test
    public void reorderTableRows() {
        By rowsLocator = By.cssSelector("#form\\:j_idt111 tbody tr");
        List<WebElement> rows = wait.until(
                ExpectedConditions.numberOfElementsToBeMoreThan(rowsLocator, 1));
        String firstRowBefore = rows.get(0).getText();
        String secondRowBefore = rows.get(1).getText();

        dragWithPause(rows.get(0), rows.get(1));

        wait.until(webDriver -> {
            List<WebElement> updatedRows = webDriver.findElements(rowsLocator);
            return !updatedRows.get(0).getText().equals(firstRowBefore)
                    || !updatedRows.get(1).getText().equals(secondRowBefore);
        });
        List<WebElement> updatedRows = driver.findElements(rowsLocator);
        Assert.assertNotEquals(updatedRows.get(0).getText(), firstRowBefore);
    }

    @Test
    public void startAndCompleteProgressBar() {
        driver.findElement(By.id("form:j_idt119")).click();

        WebElement progressLabel = driver.findElement(
                By.cssSelector("#form\\:j_idt121 .ui-progressbar-label"));
        new WebDriverWait(driver, Duration.ofSeconds(45))
                .until(webDriver -> progressLabel.getText().equals("100%"));
        Assert.assertEquals(progressLabel.getText(), "100%");
    }

    @Test
    public void adjustRangeSlider() {
        WebElement rangeDisplay = driver.findElement(By.id("form:displayRange"));
        List<WebElement> handles = wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(
                By.cssSelector("#form\\:j_idt125 .ui-slider-handle"), 1));
        String originalRange = rangeDisplay.getText();

        actions.clickAndHold(handles.get(1)).moveByOffset(50, 0).release().perform();

        wait.until(webDriver -> !rangeDisplay.getText().equals(originalRange));
        Assert.assertNotEquals(rangeDisplay.getText(), originalRange);
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private void dragWithPause(WebElement source, WebElement target) {
        actions.moveToElement(source)
                .pause(Duration.ofMillis(500))
                .clickAndHold()
                .pause(Duration.ofMillis(300))
                .moveByOffset(8, 8)
                .pause(Duration.ofMillis(200))
                .moveToElement(target)
                .pause(Duration.ofMillis(700))
                .release()
                .perform();
    }
}
