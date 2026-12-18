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
import java.util.List;

public class Dashboard_Pages {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final String URL = "https://leafground.com/dashboard.xhtml";

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get(URL);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @Test
    public void verifyDashboardPanels() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[@class='ui-panel-title' and normalize-space()='Weekly Tasks']")));

        for (String panel : List.of(
                "Resolution Center", "Team", "Chart", "Chat", "Data Table",
                "TestLeaf Timeline", "Events", "Inventory")) {
            Assert.assertTrue(
                    driver.findElement(By.xpath(
                            "//*[@class='ui-panel-title' and normalize-space()='" + panel + "']"))
                            .isDisplayed(),
                    panel + " panel should be visible.");
        }

        Assert.assertEquals(driver.getCurrentUrl().split(";")[0], URL);
    }

    @Test
    public void completeWeeklyTask() {
        By taskCheckbox = By.id("j_idt107_input");
        WebElement checkbox = driver.findElement(taskCheckbox);
        Assert.assertFalse(checkbox.isSelected(), "Daily Quiz should start unchecked.");

        driver.findElement(By.cssSelector("#j_idt107 .ui-chkbox-box")).click();

        wait.until(ExpectedConditions.elementSelectionStateToBe(taskCheckbox, true));
        Assert.assertTrue(driver.findElement(taskCheckbox).isSelected());
    }

    @Test
    public void enterResolutionCenterMessage() {
        String email = "samson@example.com";
        String message = "Please help me with my dashboard task.";

        WebElement emailField = driver.findElement(By.id("email"));
        WebElement messageField = driver.findElement(By.id("message"));
        emailField.sendKeys(email);
        messageField.sendKeys(message);

        Assert.assertEquals(emailField.getAttribute("value"), email);
        Assert.assertEquals(messageField.getAttribute("value"), message);
        Assert.assertTrue(driver.findElement(By.id("j_idt130")).isEnabled());
    }

    @Test
    public void goToNextInventoryPage() {
        By firstInventoryId = By.cssSelector("#productsTable_data tr:first-child td:first-child");
        String firstPageFirstId = wait.until(
                ExpectedConditions.visibilityOfElementLocated(firstInventoryId)).getText();

        driver.findElement(By.cssSelector(
                "#productsTable_paginator_bottom .ui-paginator-next")).click();

        wait.until(webDriver ->
                !webDriver.findElement(firstInventoryId).getText().equals(firstPageFirstId));
        Assert.assertNotEquals(driver.findElement(firstInventoryId).getText(), firstPageFirstId);
        Assert.assertTrue(driver.findElement(
                By.cssSelector("#productsTable_paginator_bottom .ui-paginator-page.ui-state-active"))
                .getText().equals("2"));
    }

    @Test
    public void sortInventoryById() {
        By inventoryTable = By.id("productsTable");
        By idHeader = By.cssSelector("#productsTable_head th[aria-label^='Id']");
        wait.until(ExpectedConditions.visibilityOfElementLocated(inventoryTable));
        WebElement header = wait.until(ExpectedConditions.elementToBeClickable(idHeader));
        header.click();

        wait.until(webDriver -> "ascending".equals(
                webDriver.findElement(idHeader).getAttribute("aria-sort")));
        Assert.assertEquals(driver.findElement(idHeader).getAttribute("aria-sort"), "ascending");
    }

    @Test
    public void navigateDashboardCalendar() {
        By titleLocator = By.cssSelector("#schedule .fc-toolbar-title");
        String currentMonth = wait.until(
                ExpectedConditions.visibilityOfElementLocated(titleLocator)).getText();

        driver.findElement(By.cssSelector("#schedule .fc-next-button")).click();

        wait.until(webDriver ->
                !webDriver.findElement(titleLocator).getText().equals(currentMonth));
        Assert.assertNotEquals(driver.findElement(titleLocator).getText(), currentMonth);

        driver.findElement(By.cssSelector("#schedule .fc-timeGridWeek-button")).click();
        wait.until(ExpectedConditions.attributeToBe(
                By.id("schedule_view"), "value", "timeGridWeek"));
        Assert.assertEquals(driver.findElement(By.id("schedule_view")).getAttribute("value"),
                "timeGridWeek");

        driver.findElement(By.cssSelector("#schedule .fc-timeGridDay-button")).click();
        wait.until(ExpectedConditions.attributeToBe(
                By.id("schedule_view"), "value", "timeGridDay"));
        Assert.assertEquals(driver.findElement(By.id("schedule_view")).getAttribute("value"),
                "timeGridDay");
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
