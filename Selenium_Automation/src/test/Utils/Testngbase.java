import java.awt.AWTException;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;

public class Testngbase {
	String baseurl = "http://leafground.com/";
	String driverpath = "D:\\Automation\\TestAutomation\\drivers\\chromedriver.exe";
	public static WebDriver driver;

//	@BeforeClass
	@BeforeTest
	public void launchBrowser() {
		System.setProperty("webdriver.chrome.driver", driverpath);
		driver = new ChromeDriver();
		driver.get(baseurl);
		driver.manage().window().maximize();
	}

	//@BeforeMethod
	
	@AfterMethod
	public void waits() throws InterruptedException {
		driver.manage().timeouts().implicitlyWait(30, TimeUnit.SECONDS);
		Thread.sleep(3000);
	}
	
	@AfterClass
	public void screenshot() throws IOException, AWTException {
	Robot robot = new Robot();
		Dimension screensize = Toolkit.getDefaultToolkit().getScreenSize();
		Rectangle rectangle = new Rectangle(screensize);
		BufferedImage source = robot.createScreenCapture(rectangle);
		int i = 1;
		long number = (long) Math.floor(((Math.random() * 90000000L) + 10000000L));
		File DestFile = new File("./snap/img" + number + ".jpg");
		ImageIO.write(source, "jpeg", DestFile);
		}

	@AfterTest
	public void closeBrowser() {
		driver.quit();
	}

}
