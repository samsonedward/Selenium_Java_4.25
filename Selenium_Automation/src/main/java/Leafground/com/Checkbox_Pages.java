package Leafground.com;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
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

public class Checkbox_Pages {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final String URL = "https://leafground.com/checkbox.xhtml";

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get(URL);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @Test
    public void selectBasicCheckbox() {
        By checkbox = By.id("j_idt87:j_idt89_input");
        Assert.assertFalse(driver.findElement(checkbox).isSelected());

        driver.findElement(By.cssSelector("#j_idt87\\:j_idt89 .ui-chkbox-box")).click();

        wait.until(ExpectedConditions.elementSelectionStateToBe(checkbox, true));
        Assert.assertTrue(driver.findElement(checkbox).isSelected());
    }

    @Test
    public void selectAjaxCheckboxAndVerifyNotification() {
        By checkbox = By.id("j_idt87:j_idt91_input");
        driver.findElement(By.cssSelector("#j_idt87\\:j_idt91 .ui-chkbox-box")).click();

        wait.until(ExpectedConditions.elementSelectionStateToBe(checkbox, true));
        Assert.assertTrue(driver.findElement(checkbox).isSelected());
        Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".ui-growl-item"))).isDisplayed());
    }

    @Test
    public void selectFavoriteLanguages() {
        List<String> selectedLanguageIds = List.of(
                "j_idt87:basic:0", "j_idt87:basic:2", "j_idt87:basic:3");

        for (String id : selectedLanguageIds) {
            driver.findElement(By.xpath("//label[@for='" + id + "']")).click();
        }

        for (String id : selectedLanguageIds) {
            Assert.assertTrue(driver.findElement(By.id(id)).isSelected(),
                    "Expected checkbox " + id + " to be selected.");
        }
        Assert.assertFalse(driver.findElement(By.id("j_idt87:basic:1")).isSelected());
    }

    @Test
    public void cycleTriStateCheckbox() {
        By state = By.id("j_idt87:ajaxTriState_input");
        By checkbox = By.cssSelector("#j_idt87\\:ajaxTriState .ui-chkbox-box");

        Assert.assertEquals(driver.findElement(state).getAttribute("value"), "0");

        driver.findElement(checkbox).click();
        wait.until(ExpectedConditions.attributeToBe(state, "value", "1"));
        driver.findElement(checkbox).click();
        wait.until(ExpectedConditions.attributeToBe(state, "value", "2"));
        driver.findElement(checkbox).click();
        wait.until(ExpectedConditions.attributeToBe(state, "value", "0"));

        Assert.assertEquals(driver.findElement(state).getAttribute("value"), "0");
    }

    @Test
    public void toggleSwitchOnAndOff() {
        By checkbox = By.id("j_idt87:j_idt100_input");
        By switchControl = By.cssSelector("#j_idt87\\:j_idt100 .ui-toggleswitch-slider");

        driver.findElement(switchControl).click();
        wait.until(ExpectedConditions.elementSelectionStateToBe(checkbox, true));
        Assert.assertTrue(driver.findElement(checkbox).isSelected());

        driver.findElement(switchControl).click();
        wait.until(ExpectedConditions.elementSelectionStateToBe(checkbox, false));
        Assert.assertFalse(driver.findElement(checkbox).isSelected());
    }

    @Test
    public void verifyDisabledCheckbox() {
        WebElement checkbox = driver.findElement(By.id("j_idt87:j_idt102_input"));

        Assert.assertFalse(checkbox.isEnabled());
        Assert.assertFalse(checkbox.isSelected());
    }

    @Test
    public void selectMultipleCities() {
        WebElement menu = driver.findElement(By.id("j_idt87:multiple"));
        By menuInput = By.id("j_idt87:multiple_focus");
        if ("false".equals(menu.getAttribute("aria-expanded"))) {
            driver.findElement(By.cssSelector(
                    "#j_idt87\\:multiple .ui-selectcheckboxmenu-trigger")).click();
        }
        wait.until(ExpectedConditions.attributeToBe(menuInput, "aria-expanded", "true"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("j_idt87:multiple_panel")));

        selectCity("London");
        selectCity("Paris");

        WebElement miami = driver.findElement(By.cssSelector(
                "#j_idt87\\:multiple_panel li[data-item-value='Miami']"));
        Assert.assertFalse(miami.getAttribute("class").contains("ui-selectcheckboxmenu-checked"));
    }

    private void selectCity(String city) {
        WebElement option = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#j_idt87\\:multiple_panel li[data-item-value='" + city + "']")));
        WebElement checkbox = option.findElement(By.cssSelector(".ui-chkbox-box"));
        new Actions(driver).moveToElement(checkbox).click().perform();

        wait.until(webDriver -> option.getAttribute("class")
                .contains("ui-selectcheckboxmenu-checked"));
        Assert.assertTrue(option.getAttribute("class").contains("ui-selectcheckboxmenu-checked"),
                "Expected " + city + " to be selected.");
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
