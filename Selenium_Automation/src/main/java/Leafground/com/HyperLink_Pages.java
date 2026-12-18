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

public class HyperLink_Pages {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final String URL = "https://leafground.com/link.xhtml";

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get(URL);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @Test
    public void navigateToDashboard() {
        driver.findElement(By.xpath("(//a[normalize-space()='Go to Dashboard'])[1]")).click();

        wait.until(ExpectedConditions.urlContains("dashboard.xhtml"));
        Assert.assertTrue(driver.getCurrentUrl().contains("dashboard.xhtml"));
    }

    @Test
    public void inspectDestinationWithoutClicking() {
        WebElement destinationLink = driver.findElement(
                By.linkText("Find the URL without clicking me."));

        Assert.assertTrue(destinationLink.getAttribute("href").contains("grid.xhtml"));
        Assert.assertTrue(driver.getCurrentUrl().contains("link.xhtml"),
                "Checking a link destination should not navigate away from the links page.");
    }

    @Test
    public void verifyBrokenLinkDestination() {
        WebElement brokenLink = driver.findElement(By.linkText("Broken?"));

        Assert.assertTrue(brokenLink.getAttribute("href").endsWith("/lists.xhtml"),
                "The broken link should point to the missing lists.xhtml destination.");
    }

    @Test
    public void verifyDuplicateDashboardLinks() {
        List<WebElement> dashboardLinks = driver.findElements(
                By.xpath("//a[normalize-space()='Go to Dashboard']"));

        Assert.assertEquals(dashboardLinks.size(), 2,
                "The page should contain two dashboard links.");
        Assert.assertEquals(
                dashboardLinks.get(0).getAttribute("href"),
                dashboardLinks.get(1).getAttribute("href"));
    }

    @Test
    public void countPageAndLayoutLinks() {
        int pageLinkCount = driver.findElements(By.tagName("a")).size();
        int layoutLinkCount = driver.findElements(By.cssSelector("#menuform a")).size();

        Assert.assertTrue(pageLinkCount > 0);
        Assert.assertTrue(layoutLinkCount > 0);
        System.out.println("Links on the page: " + pageLinkCount);
        System.out.println("Links in the layout: " + layoutLinkCount);
    }

    @Test
    public void verifyCountLinksDestination() {
        WebElement pageCountLink = driver.findElement(
                By.linkText("How many links in this page?"));
        WebElement layoutCountLink = driver.findElement(
                By.linkText("How many links in this layout?"));

        Assert.assertTrue(pageCountLink.getAttribute("href").contains("grid.xhtml"));
        Assert.assertTrue(layoutCountLink.getAttribute("href").endsWith("/list.xhtml"));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
