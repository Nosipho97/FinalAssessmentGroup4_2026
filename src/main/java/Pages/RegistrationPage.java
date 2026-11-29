
package Pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class RegistrationPage {

    private WebDriver driver;
    private WebDriverWait wait;

    private By signupButton = By.id("signup-toggle");
    private By firstNameField = By.id("register-firstName");
    private By lastNameField = By.id("register-lastName");
    private By emailField = By.id("register-email");
    private By passwordField = By.id("register-password");
    private By groupDropdown = By.id("register-group");

    public RegistrationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(
                driver, Duration.ofSeconds(15)
        );
    }

    // Open website and registration form
    public void openWebsite() {

        driver.get(
                "https://ndosisimplifiedautomation.vercel.app/#/practice"
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(signupButton)
        ).click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(firstNameField)
        );

        System.out.println("Registration page opened successfully!");
    }

    // Register a new user

    public void registerUser(String firstName, String lastName,
                             String email, String password) {

        // Enter first name
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("register-firstName")
        )).sendKeys(firstName);

        // Enter last name
        driver.findElement(By.id("register-lastName"))
                .sendKeys(lastName);

        // Enter email
        driver.findElement(By.id("register-email"))
                .sendKeys(email);

        // Enter password
        driver.findElement(By.id("register-password"))
                .sendKeys(password);

        // Confirm password using the same generated password
        driver.findElement(By.id("register-confirmPassword"))
                .sendKeys(password);

        // Select group
        WebElement groupElement = driver.findElement(
                By.id("register-group")
        );

        Select groupSelect = new Select(groupElement);
        groupSelect.selectByVisibleText("Do Not Use (2026)");

        // Click Create Account
        By createButton = By.id("register-submit");

        wait.until(ExpectedConditions.elementToBeClickable(createButton))
                .click();

        System.out.println("Create Account button clicked!");

        // Handle registration result
        try {
            wait.until(ExpectedConditions.alertIsPresent());


        Alert alert = driver.switchTo().alert();
            String message = alert.getText();

            System.out.println("Registration message: " + message);

            alert.accept();

            if (message.toLowerCase().contains("success")) {
                System.out.println("Registration successful!");
            } else {
                throw new RuntimeException(
                        "Registration was rejected: " + message
                );
            }

        } catch (org.openqa.selenium.TimeoutException e) {
            System.out.println(
                    "No browser alert appeared. Registration still needs verification."
            );
        }
    }
}