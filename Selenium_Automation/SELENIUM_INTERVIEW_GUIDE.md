# Selenium Automation Interview Preparation (Java + Leafground)

This guide consolidates Selenium 4 and TestNG interview examples with the Leafground practice pages already represented in this project. The site can change its DOM, so confirm a locator on the live page before using it. Use only public practice content and test data you are authorized to enter.

## Leafground practice code in this project

The existing page classes are located in `src\main\java\Leafground\com`. Use these as the hands-on practice set, and explain the locator, wait, action, and assertion choices in an interview.

| Class | Practice area |
|---|---|
| `Dashboard_Pages` | Dashboard widgets, checkbox state, table pagination and sorting, calendar controls |
| `Auth_Pages` | Authentication page, browser tab, authenticated state |
| `Alert_Pages` | JavaScript alerts and prompt handling |
| `Button_Pages` | Button state, dimensions, position, color, hover |
| `Calendar_Pages` | Date and calendar interactions |
| `Checkbox_Pages` | Checkbox selection and conditional clicks |
| `Drag_Pages` | Drag-and-drop interactions |
| `Edit_Pages` | Text fields, input, and editing controls |
| `Frame_Pages` | Switching into and out of frames |
| `Link_Pages` | Link navigation and destination checks |
| `Radio_Pages` | Radio button selection |
| `Select_Pages` | Native and custom dropdown selection |
| `Waits_Pages` | Explicit waits and dynamic element handling |
| `Window_Pages` | Multiple windows and tabs |

### Suggested interview practice order

1. Start a browser and explain driver setup and teardown.
2. Locate a field or control and justify the locator strategy.
3. Use an explicit wait for the exact state needed, then perform an action.
4. Assert the visible outcome, not just that the action did not throw.
5. Handle one advanced browser interaction: alert, iframe, window, drag-and-drop, or dynamic wait.
6. Explain how you would capture failure evidence and keep the test isolated.

The source classes above are demonstrations, not a single unified framework. The following snippets are reusable patterns to adapt to a Leafground page.

### Complete Leafground dashboard example

This standalone TestNG example opens the Leafground dashboard, waits for a widget, selects its task checkbox only when needed, and verifies the result. Add it under `src\test\java\Leafground\com` in a test-source setup, or adapt it to the existing `Dashboard_Pages` class.

```java
package Leafground.com;

import java.time.Duration;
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

public class DashboardInterviewTest {
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("https://leafground.com/dashboard.xhtml");
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @Test
    public void selectWeeklyTask() {
        By weeklyTasksTitle = By.xpath(
                "//*[@class='ui-panel-title' and normalize-space()='Weekly Tasks']");
        wait.until(ExpectedConditions.visibilityOfElementLocated(weeklyTasksTitle));

        By taskInput = By.id("j_idt107_input");
        WebElement checkbox = wait.until(
                ExpectedConditions.presenceOfElementLocated(taskInput));

        if (!checkbox.isSelected()) {
            driver.findElement(By.cssSelector("#j_idt107 .ui-chkbox-box")).click();
        }

        wait.until(ExpectedConditions.elementSelectionStateToBe(taskInput, true));
        Assert.assertTrue(driver.findElement(taskInput).isSelected(),
                "The weekly task should be selected.");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
```

Selenium Manager in Selenium 4.25 can manage the Chrome driver in a standard local setup. If your environment requires a separately configured driver or remote browser, configure that in test setup rather than hard-coding machine-specific paths.

## 1. Launch a browser and open an application

```java
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class LaunchBrowser {
    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.get("https://www.google.com");
            System.out.println(driver.getTitle());
        } finally {
            driver.quit();
        }
    }
}
```

Selenium Manager (included in modern Selenium) can locate and manage the browser driver automatically. `quit()` closes the browser session and all its windows; use `finally` so cleanup still happens if a step fails.

## 2. Wait for a condition (explicit wait)

```java
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username")));
```

**Why use an explicit wait instead of `Thread.sleep()`?** An explicit wait polls for a specific condition and continues as soon as it is satisfied, up to its timeout. `Thread.sleep()` always blocks for the full duration, even if the page is ready sooner, and does not verify that anything is ready.

## 3. Automate a login

```java
driver.findElement(By.id("username")).sendKeys("admin");
driver.findElement(By.id("password")).sendKeys("admin123");
driver.findElement(By.id("loginBtn")).click();
```

In a real test, keep credentials out of source control and wait for an observable post-login condition (for example, a dashboard element) rather than assuming the click succeeded.

## 4. Select an HTML dropdown

`Select` works with a native HTML `<select>` element, not a custom JavaScript dropdown.

```java
import org.openqa.selenium.support.ui.Select;

Select country = new Select(driver.findElement(By.id("country")));
country.selectByVisibleText("India");
```

Other options include `selectByValue(...)` and `selectByIndex(...)`.

## 5. Read a dynamic web table

```java
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

List<WebElement> rows =
        driver.findElements(By.xpath("//table/tbody/tr"));

for (WebElement row : rows) {
    System.out.println(row.getText());
}
```

For dynamic pages, wait for the table or its rows to appear before reading them. Prefer a locator scoped to the specific table if the page contains more than one.

## 6. Click a checkbox only when needed

```java
WebElement checkbox = driver.findElement(By.id("rememberMe"));

if (!checkbox.isSelected()) {
    checkbox.click();
}
```

This makes the action idempotent: running it repeatedly leaves the checkbox selected instead of toggling it back off.

## 7. Handle a JavaScript alert

Wait for the alert before switching to it:

```java
import java.time.Duration;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
Alert alert = wait.until(ExpectedConditions.alertIsPresent());

System.out.println(alert.getText());
alert.accept(); // Confirm the alert
// Use alert.dismiss() instead when the test should cancel it.
```

`Alert` is `org.openqa.selenium.Alert`. Accept and dismiss are alternatives; choose the one that matches the expected behavior.

## 8. Switch between browser windows or tabs

Window handles are identifiers, not ordered positions. Find the new handle by comparing it to the original:

```java
import java.util.Set;

String parent = driver.getWindowHandle();
Set<String> handles = driver.getWindowHandles();

for (String handle : handles) {
    if (!handle.equals(parent)) {
        driver.switchTo().window(handle);
        break;
    }
}

// Assert the expected page, for example:
// assert driver.getTitle().contains("New Tab");
```

When multiple new windows may open, identify the intended one by title or URL and fail clearly if it is not found. Switch back with `driver.switchTo().window(parent)`.

## 9. Capture a screenshot when a TestNG test fails

One approach is a TestNG listener:

```java
import java.io.File;
import java.io.IOException;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class ScreenshotListener implements ITestListener {
    @Override
    public void onTestFailure(ITestResult result) {
        Object instance = result.getInstance();
        if (!(instance instanceof HasWebDriver)) {
            throw new IllegalStateException(
                    "Test instance must implement HasWebDriver");
        }

        WebDriver driver = ((HasWebDriver) instance).getDriver();
        if (driver == null) {
            throw new IllegalStateException("Test WebDriver is not available");
        }

        File screenshot =
                ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        File destination = new File(
                "target/screenshots/" + result.getName() + ".png");
        try {
            FileUtils.forceMkdirParent(destination);
            FileUtils.copyFile(screenshot, destination);
        } catch (IOException e) {
            throw new RuntimeException("Could not save failure screenshot", e);
        }
    }
}
```

`HasWebDriver` represents a small project-specific interface that exposes the test's driver:

```java
import org.openqa.selenium.WebDriver;

public interface HasWebDriver {
    WebDriver getDriver();
}
```

Register the listener with TestNG (for example, using `@Listeners(ScreenshotListener.class)`). Keep the driver alive until the listener runs; do not quit it in an `@AfterMethod` that executes before the failure callback. In a larger framework, use a unique filename per test invocation and include the test class to avoid overwrites.

**Interview answer:** Attach screenshots automatically from a test listener or framework hook when the test result is a failure. Ensure the hook can access the active driver and stores the image in a predictable, unique location.

## 10. Use JavaScript to click (only when appropriate)

```java
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;

WebElement element = driver.findElement(By.id("submit"));
((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
```

Prefer `element.click()` first. A JavaScript click bypasses normal user interaction and may hide an overlay, visibility, or interactability problem; use it only when the application or test specifically requires it.

## 11. Scroll the page

```java
((JavascriptExecutor) driver).executeScript("window.scrollBy(0, 500);");
```

To scroll a particular element into view:

```java
((JavascriptExecutor) driver)
        .executeScript("arguments[0].scrollIntoView(true);", element);
```

## 12. Hover over an element

```java
import org.openqa.selenium.interactions.Actions;

new Actions(driver)
        .moveToElement(driver.findElement(By.id("menu")))
        .perform();
```

## 13. Drag and drop

```java
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

WebElement source = driver.findElement(By.id("source"));
WebElement target = driver.findElement(By.id("target"));

new Actions(driver).dragAndDrop(source, target).perform();
```

Some custom controls do not respond to the browser's native drag-and-drop events; verify the result and use the interaction strategy supported by the application.

## 14. Retry a failed TestNG test

```java
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public class RetryAnalyzer implements IRetryAnalyzer {
    private int count = 0;
    private static final int MAX_RETRIES = 2;

    @Override
    public boolean retry(ITestResult result) {
        if (count < MAX_RETRIES) {
            count++;
            return true;
        }
        return false;
    }
}
```

Apply it to a test with `@Test(retryAnalyzer = RetryAnalyzer.class)`. This allows up to two retries after the initial attempt. Retries can help diagnose transient failures, but they should not conceal flaky tests or real defects.

## 15. Read a cell from Excel with Apache POI

```java
import java.io.FileInputStream;
import java.io.IOException;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

String username;
try (FileInputStream input = new FileInputStream("testdata.xlsx");
     Workbook workbook = WorkbookFactory.create(input)) {
    username = new DataFormatter().formatCellValue(
            workbook.getSheet("Login").getRow(1).getCell(0));
}
```

`DataFormatter` reads displayed values consistently across common Excel cell types. Check that the sheet, row, and cell exist when the file is not controlled by the test.

## 16. Handle a stale element reference

A stale element refers to a DOM node that has been replaced or refreshed. Re-locate it after the update; retry only a bounded number of times:

```java
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;

By saveButton = By.id("save");
boolean clicked = false;

for (int attempt = 0; attempt < 2 && !clicked; attempt++) {
    try {
        WebElement button = driver.findElement(saveButton);
        button.click();
        clicked = true;
    } catch (StaleElementReferenceException e) {
        if (attempt == 1) {
            throw e;
        }
    }
}
```

Avoid an unbounded retry or repeatedly acting on the same stale `WebElement`. If the page has a known update condition, wait for that condition and then locate the element again.

## 17. Use a fluent wait

```java
import java.time.Duration;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;

Wait<WebDriver> wait = new FluentWait<>(driver)
        .withTimeout(Duration.ofSeconds(20))
        .pollingEvery(Duration.ofSeconds(2))
        .ignoring(NoSuchElementException.class);

WebElement login = wait.until(
        d -> d.findElement(By.id("login")));
```

`WebDriverWait` is a specialized fluent wait commonly used for Selenium's expected conditions. Use a fluent wait when you need custom polling 
or explicitly selected ignored exceptions; avoid ignoring exceptions broadly.

## 18. Choose Selenium locators

```java
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

WebElement byId = driver.findElement(By.id("username"));
WebElement byName = driver.findElement(By.name("password"));
WebElement byCss = driver.findElement(
        By.cssSelector("button[data-testid='login']"));
WebElement byXPath = driver.findElement(
        By.xpath("//button[normalize-space()='Sign in']"));
```

Prefer stable, unique IDs or attributes intended for testing (such as `data-testid`). Use CSS selectors for straightforward attribute and hierarchy matches; use XPath when text or relationships between elements are needed. Avoid absolute XPath and generated CSS classes because layout and build changes can make them brittle. Verify uniqueness when an element is expected to have a single match.

## 19. Add messages to a TestNG report

```java
import org.testng.Reporter;
import org.testng.annotations.Test;

public class LoginTest {
    @Test
    public void loginShowsDashboard() {
        Reporter.log("Opening the login page", true);
        // Perform Selenium steps and assertions here.
        Reporter.log("Verified the dashboard is displayed", true);
    }
}
```



## 20. Use the Page Object Model

Keep page locators and actions in a page class, while the test describes the user journey and assertions:

```java
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage {
    private final WebDriver driver;
    private final By username = By.id("username");
    private final By password = By.id("password");
    private final By loginButton = By.id("loginBtn");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    public void login(String user, String pass) {
        driver.findElement(username).sendKeys(user);
        driver.findElement(password).sendKeys(pass);
        driver.findElement(loginButton).click();
    }
}
```

Pass the same test's driver into page objects; avoid creating hidden drivers inside page classes. Keep assertions primarily in tests so page objects represent page behavior without obscuring what the test verifies.

## 21. Set up and tear down a TestNG WebDriver

```java
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public class BaseTest implements HasWebDriver {
    protected WebDriver driver;

    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    @Override
    public WebDriver getDriver() {
        return driver;
    }
}
```

`@BeforeMethod` runs before each test method and `@AfterMethod` runs afterward. `alwaysRun = true` helps ensure cleanup occurs even when a test fails. If a failure listener needs the driver for a screenshot, confirm TestNG invokes that listener while the driver is still available; adjust lifecycle design rather than silently skipping the artifact.

## 22. Switch into and out of an iframe

```java
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(
        By.id("paymentFrame")));

driver.findElement(By.id("cardNumber")).sendKeys("4111111111111111");
driver.switchTo().defaultContent();
```

WebDriver must switch into the frame before locating its elements. Use `driver.switchTo().parentFrame()` to return one level, or `defaultContent()` to return to the top-level page. Prefer test data that is explicitly approved for the environment.

## 23. Run a data-driven TestNG test

```java
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LoginDataTest extends BaseTest {
    @DataProvider(name = "loginData")
    public Object[][] loginData() {
        return new Object[][] {
                {"valid-user", "valid-password"},
                {"another-user", "another-password"}
        };
    }

    @Test(dataProvider = "loginData")
    public void loginWithCredentials(String username, String password) {
        driver.get("https://example.test/login");
        new LoginPage(driver).login(username, password);
        // Assert the expected result for each data set.
    }
}
```

Use non-production test credentials and keep secrets out of source control. Make each data set independent, and assert the expected outcome rather than only checking that the test did not throw an exception.

## 24. Run TestNG tests in parallel safely

TestNG can run test methods in parallel through suite configuration:

```xml
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="Selenium suite" parallel="methods" thread-count="3">
    <test name="UI tests">
        <classes>
            <class name="tests.LoginDataTest"/>
        </classes>
    </test>
</suite>
```

Parallel tests must not share a mutable WebDriver. Use one driver per test thread (commonly via `ThreadLocal<WebDriver>` in a driver manager), isolate test data, and quit each thread's driver in teardown. Also ensure the grid/browser capacity and application can support the chosen concurrency; otherwise reduce `thread-count` or run tests serially.

TestNG creates default HTML and XML reports after a test run; `Reporter.log` adds diagnostic messages to the TestNG report (and the console when the second argument is `true`). For richer dashboards, teams commonly integrate a reporting library or CI reporting plugin, but the report should preserve the real pass/fail result and link to failure artifacts.
