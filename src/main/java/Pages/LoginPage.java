
package Pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {

    private WebDriver driver;
    private WebDriverWait wait;

    private By emailField = By.id("login-email");
    private By passwordField = By.id("login-password");
    private By loginButton = By.id("login-submit");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void login(String email, String password) {

        WebElement emailInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(emailField)
        );

        WebElement passwordInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(passwordField)
        );

        // Clear and enter email
        emailInput.clear();
        emailInput.sendKeys(email);

        // Clear and enter password
        passwordInput.clear();
        passwordInput.sendKeys(password);

        System.out.println("Email entered: "
                + emailInput.getAttribute("value"));

        System.out.println("Password entered successfully.");

        // Click login
        wait.until(
                ExpectedConditions.elementToBeClickable(loginButton)
        ).click();

        System.out.println("Login button clicked.");

        // Wait for login result
        try {
            WebDriverWait shortWait =
                    new WebDriverWait(driver, Duration.ofSeconds(8));

            shortWait.until(
                    ExpectedConditions.alertIsPresent()
            );

            String message = driver.switchTo().alert().getText();

            driver.switchTo().alert().accept();

            throw new RuntimeException(
                    "Login failed: " + message
            );

        } catch (org.openqa.selenium.TimeoutException e) {
            System.out.println("No login error alert detected.");
        }
    }

    public void logout() {

        By logoutButton = By.xpath(
                "//*[self::button or self::a][.//span[normalize-space()='Logout']]"
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(logoutButton)
        ).click();

        System.out.println("Logged out successfully!");
    }
}
