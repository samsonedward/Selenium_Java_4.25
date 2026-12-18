package Leafground.com;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class Dropdown_Select_Pages {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final String URL = "https://leafground.com/select.xhtml";

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get(URL);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @Test
    public void selectFavoriteAutomationTool() {
        WebElement toolDropdown = driver.findElement(By.cssSelector("select.ui-selectonemenu"));
        new Select(toolDropdown).selectByVisibleText("Selenium");

        Assert.assertEquals(new Select(toolDropdown).getFirstSelectedOption().getText(), "Selenium");
    }

    @Test
    public void selectCountryAndVerifyCitiesLoad() {
        selectPrimeFacesOption("country", "India");

        By cityOptions = By.cssSelector("#j_idt87\\:city_panel li.ui-selectonemenu-item");
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(cityOptions, 0));
        List<WebElement> cities = driver.findElements(cityOptions);
        Assert.assertTrue(cities.stream().anyMatch(city -> city.getText().equals("Chennai")),
                "Selecting India should load Chennai in the city list.");

        selectPrimeFacesOption("city", "Chennai");
        Assert.assertEquals(driver.findElement(By.id("j_idt87:city_label")).getText(), "Chennai");
    }

    @Test
    public void selectMultipleCoursesFromAutocomplete() {
        By courseInput = By.id("j_idt87:auto-complete_input");
        WebElement input = driver.findElement(courseInput);
        input.sendKeys("Selenium");

        By suggestions = By.cssSelector("#j_idt87\\:auto-complete_panel li");
        WebElement seleniumSuggestion = wait.until(webDriver -> webDriver.findElements(suggestions)
                .stream()
                .filter(option -> option.isDisplayed() && option.getText().contains("Selenium"))
                .findFirst()
                .orElse(null));
        Assert.assertNotNull(seleniumSuggestion, "Expected a Selenium course suggestion.");
        seleniumSuggestion.click();

        input = driver.findElement(courseInput);
        input.sendKeys("Playwright");
        WebElement playwrightSuggestion = wait.until(webDriver -> webDriver.findElements(suggestions)
                .stream()
                .filter(option -> option.isDisplayed() && option.getText().contains("Playwright"))
                .findFirst()
                .orElse(null));
        Assert.assertNotNull(playwrightSuggestion, "Expected a Playwright course suggestion.");
        playwrightSuggestion.click();

        List<WebElement> selectedCourses = driver.findElements(
                By.cssSelector("#j_idt87\\:auto-complete .ui-autocomplete-token-label"));
        Assert.assertEquals(selectedCourses.size(), 2);
        Assert.assertTrue(selectedCourses.stream().anyMatch(course -> course.getText().contains("Selenium")));
        Assert.assertTrue(selectedCourses.stream().anyMatch(course -> course.getText().contains("Playwright")));
    }

    @Test
    public void selectLanguageAndVerifyRelatedValue() {
        selectPrimeFacesOption("lang", "English");

        By valueOptions = By.cssSelector("#j_idt87\\:value_panel li.ui-selectonemenu-item");
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(valueOptions, 0));
        Assert.assertTrue(driver.findElements(valueOptions).stream()
                .anyMatch(option -> option.getText().equals("Two")),
                "Selecting a language should load the value Two.");

        selectPrimeFacesOption("value", "Two");
        Assert.assertEquals(driver.findElement(By.id("j_idt87:value_label")).getText(), "Two");
    }

    private void selectPrimeFacesOption(String menuId, String optionText) {
        By menu = By.id("j_idt87:" + menuId);
        driver.findElement(menu).click();

        By option = By.xpath("//*[@id='j_idt87:" + menuId
                + "_panel']//li[normalize-space()='" + optionText + "']");
        wait.until(ExpectedConditions.elementToBeClickable(option)).click();

        By label = By.id("j_idt87:" + menuId + "_label");
        wait.until(ExpectedConditions.textToBe(label, optionText));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
