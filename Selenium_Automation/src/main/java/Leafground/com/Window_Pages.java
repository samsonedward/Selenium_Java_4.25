package Leafground.com;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Set;

public class Window_Pages {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final String URL = "https://leafground.com/window.xhtml";

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get(URL);
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    @Test
    public void openAndVerifyNewWindow() {
        String primaryWindow = driver.getWindowHandle();

        driver.findElement(By.id("j_idt88:new")).click();
        waitForWindowCount(2);

        String newWindow = getNewWindowHandle(primaryWindow);
        driver.switchTo().window(newWindow);
        wait.until(webDriver -> webDriver.getCurrentUrl().contains("dashboard.xhtml"));
        Assert.assertTrue(driver.getCurrentUrl().contains("dashboard.xhtml"));

        driver.close();
        driver.switchTo().window(primaryWindow);
        Assert.assertTrue(driver.getCurrentUrl().contains("window.xhtml"));
    }

    @Test
    public void findNumberOfOpenedTabs() {
        String primaryWindow = driver.getWindowHandle();

        driver.findElement(By.id("j_idt88:j_idt91")).click();
        waitForWindowCount(3);

        Set<String> windows = driver.getWindowHandles();
        Assert.assertEquals(windows.size(), 3, "Expected two new windows and the primary window.");

        boolean foundTableWindow = false;
        boolean foundDashboardWindow = false;
        for (String window : windows) {
            driver.switchTo().window(window);
            String currentUrl = driver.getCurrentUrl();
            foundTableWindow |= currentUrl.contains("table.xhtml");
            foundDashboardWindow |= currentUrl.contains("dashboard.xhtml");
        }

        Assert.assertTrue(foundTableWindow, "The table window should be open.");
        Assert.assertTrue(foundDashboardWindow, "The dashboard window should be open.");
        driver.switchTo().window(primaryWindow);
    }

    @Test
    public void closeAllWindowsExceptPrimary() {
        String primaryWindow = driver.getWindowHandle();

        driver.findElement(By.id("j_idt88:j_idt93")).click();
        waitForWindowCount(4);
        Assert.assertEquals(driver.getWindowHandles().size(), 4,
                "Expected three new windows before closing extras.");

        for (String window : new ArrayList<>(driver.getWindowHandles())) {
            if (!window.equals(primaryWindow)) {
                driver.switchTo().window(window);
                driver.close();
            }
        }

        driver.switchTo().window(primaryWindow);
        Assert.assertEquals(driver.getWindowHandles().size(), 1);
        Assert.assertTrue(driver.getCurrentUrl().contains("window.xhtml"));
    }

    @Test
    public void waitForTwoNewTabsToOpen() {
        String primaryWindow = driver.getWindowHandle();

        driver.findElement(By.id("j_idt88:j_idt95")).click();
        waitForWindowCount(3);

        Set<String> windows = driver.getWindowHandles();
        Assert.assertEquals(windows.size(), 3, "Expected two delayed windows and the primary window.");

        boolean foundTableWindow = false;
        boolean foundDashboardWindow = false;
        for (String window : windows) {
            driver.switchTo().window(window);
            String currentUrl = driver.getCurrentUrl();
            foundTableWindow |= currentUrl.contains("table.xhtml");
            foundDashboardWindow |= currentUrl.contains("dashboard.xhtml");
        }

        Assert.assertTrue(foundTableWindow, "The delayed table window should be open.");
        Assert.assertTrue(foundDashboardWindow, "The delayed dashboard window should be open.");
        driver.switchTo().window(primaryWindow);
    }

    private void waitForWindowCount(int expectedCount) {
        wait.until(webDriver -> webDriver.getWindowHandles().size() == expectedCount);
    }

    private String getNewWindowHandle(String primaryWindow) {
        return driver.getWindowHandles().stream()
                .filter(window -> !window.equals(primaryWindow))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("The new browser window did not open."));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
