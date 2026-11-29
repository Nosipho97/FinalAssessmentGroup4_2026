
package Utilities;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.nio.file.Files;
import java.nio.file.Paths;

public class ScreenshotHelper {

    // Take screenshot and save it in the screenshots folder
    public static String takeScreenshot(
            WebDriver driver, String stepName, String runDate) {

        try {
            Files.createDirectories(Paths.get("target/screenshots"));

            String fileName =
                    "target/screenshots/" + runDate + "_" + stepName + ".png";

            byte[] screenshot =
                    ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);

            Files.write(Paths.get(fileName), screenshot);

            System.out.println("Screenshot saved: " + fileName);

            return fileName;

        } catch (Exception e) {
            System.out.println("Screenshot failed: " + e.getMessage());
            return null;
        }
    }

    // Take screenshot as Base64 for ExtentReports
    public static String takeScreenshotBase64(WebDriver driver) {

        return ((TakesScreenshot) driver)
                .getScreenshotAs(OutputType.BASE64);
    }
}
