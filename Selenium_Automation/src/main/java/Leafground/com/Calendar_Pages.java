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
import java.time.LocalDate;
import java.util.List;

public class Calendar_Pages {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final String URL = "https://leafground.com/calendar.xhtml";
    private static final By SCHEDULE = By.id("j_idt87:schedule");
    private static final By EVENT_DIALOG = By.id("j_idt87:j_idt90");
    private static final By ALL_DAY_INPUT = By.id("j_idt87:allDay_input");
    private static final By ALL_DAY_TOGGLE =
            By.cssSelector("#j_idt87\\:allDay .ui-chkbox-box");

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get(URL);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("#j_idt87\\:schedule .fc-daygrid-day[data-date]")));
    }

    @Test
    public void changeCalendarViews() {
        By view = By.id("j_idt87:schedule_view");

        driver.findElement(By.cssSelector("#j_idt87\\:schedule .fc-timeGridWeek-button")).click();
        wait.until(ExpectedConditions.attributeToBe(view, "value", "timeGridWeek"));
        Assert.assertEquals(driver.findElement(view).getAttribute("value"), "timeGridWeek");

        driver.findElement(By.cssSelector("#j_idt87\\:schedule .fc-timeGridDay-button")).click();
        wait.until(ExpectedConditions.attributeToBe(view, "value", "timeGridDay"));
        Assert.assertEquals(driver.findElement(view).getAttribute("value"), "timeGridDay");

        driver.findElement(By.cssSelector("#j_idt87\\:schedule .fc-dayGridMonth-button")).click();
        wait.until(ExpectedConditions.attributeToBe(view, "value", "dayGridMonth"));
        Assert.assertEquals(driver.findElement(view).getAttribute("value"), "dayGridMonth");
    }

    @Test
    public void openEventDetailsForCalendarDate() {
        WebElement dateCell = findUpcomingDateCell();
        dateCell.click();

        Assert.assertTrue(wait.until(
                ExpectedConditions.visibilityOfElementLocated(EVENT_DIALOG)).isDisplayed());
        Assert.assertEquals(
                driver.findElement(By.id("j_idt87:j_idt90_title")).getText(),
                "Event Details");
        Assert.assertTrue(driver.findElement(By.id("j_idt87:title")).isDisplayed());
    }

    @Test
    public void createCalendarEvent() {
        String eventTitle = "Selenium Event " + System.currentTimeMillis();
        findUpcomingDateCell().click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(EVENT_DIALOG));
        driver.findElement(By.id("j_idt87:title")).sendKeys(eventTitle);
        wait.until(ExpectedConditions.elementToBeClickable(ALL_DAY_TOGGLE)).click();
        wait.until(ExpectedConditions.elementToBeSelected(ALL_DAY_INPUT));
        driver.findElement(By.id("j_idt87:addButton")).click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(EVENT_DIALOG));
        Assert.assertTrue(wait.until(ExpectedConditions.textToBePresentInElementLocated(
                SCHEDULE, eventTitle)), "The saved event should appear on the calendar.");
    }

    @Test
    public void resetEventDetailsForm() {
        findUpcomingDateCell().click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(EVENT_DIALOG));

        WebElement title = driver.findElement(By.id("j_idt87:title"));
        title.sendKeys("Temporary event");
        driver.findElement(By.id("j_idt87:j_idt100")).click();

        Assert.assertEquals(title.getAttribute("value"), "");
        Assert.assertFalse(driver.findElement(ALL_DAY_INPUT).isSelected());
    }

    private WebElement findUpcomingDateCell() {
        List<WebElement> dateCells = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                By.cssSelector("#j_idt87\\:schedule .fc-daygrid-day[data-date]")));
        LocalDate today = LocalDate.now();

        return dateCells.stream()
                .filter(cell -> {
                    String date = cell.getAttribute("data-date");
                    return date != null && !LocalDate.parse(date).isBefore(today);
                })
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No current or future date is available in the displayed calendar."));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
