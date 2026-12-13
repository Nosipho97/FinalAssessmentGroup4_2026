// This class manage Chrome, WebDriver, waits and ExtentReports.
package Base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import Utilities.ExtentReportManager;
import Utilities.ScreenshotHelper;

import java.time.Duration;

public class BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected ExtentReports extent;
    protected ExtentTest test;

    @BeforeEach
    public void setup() {

        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();

        driver = new ChromeDriver(options);
        driver.manage().window().setSize(
                new org.openqa.selenium.Dimension(1920, 1080)
        );

        if (System.getenv("CI") != null) {
            options.addArguments(
                    "--headless=new",
                    "--no-sandbox",
                    "--disable-dev-shm-usage"
            );
        }

        driver = new ChromeDriver(options);

        wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        extent = ExtentReportManager.getInstance();
        test = extent.createTest("Ndosi Final Assessment");
    }

    protected void shot(String stepName, String message) {

        try {
            String file = ScreenshotHelper.takeScreenshot(
                    driver, stepName, ExtentReportManager.runDate
            );

            String image = ScreenshotHelper.takeScreenshotBase64(driver);

            test.addScreenCaptureFromBase64String(image, stepName);
            test.log(Status.PASS, message + " | Screenshot: " + file);

        } catch (Exception e) {
            test.log(Status.WARNING,
                    "Screenshot could not be captured: " + e.getMessage());
        }
    }

    @AfterEach
    public void tearDown() {

        try {
            if (driver != null) {
                driver.quit();
            }
        } finally {
            if (extent != null) {
                extent.flush();
            }
        }
    }
}
