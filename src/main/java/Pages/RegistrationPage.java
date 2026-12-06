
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

    // Registration form elements
    private By signupButton = By.id("signup-toggle");
    private By firstNameField = By.id("register-firstName");
    private By lastNameField = By.id("register-lastName");
    private By emailField = By.id("register-email");
    private By passwordField = By.id("register-password");
    private By groupDropdown = By.id("register-group");

    // Set up the browser and wait for elements to load
    public RegistrationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // Opens the website and displays the registration form
    public void openWebsite() {

        driver.get("https://ndosisimplifiedautomation.vercel.app/#/practice");

        wait.until(ExpectedConditions.elementToBeClickable(signupButton))
                .click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameField));

        System.out.println("Registration page opened successfully!");
    }

    // Fills in the registration details, selects a group and submits the form
    public void registerUser(String firstName, String lastName,
                             String email, String password) {

        // Enter the user's personal and login details
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameField))
                .sendKeys(firstName);

        driver.findElement(lastNameField).sendKeys(lastName);
        driver.findElement(emailField).sendKeys(email);
        driver.findElement(passwordField).sendKeys(password);

        // Enter the same password to confirm the registration
        driver.findElement(By.id("register-confirmPassword"))
                .sendKeys(password);


        // Wait until the website has loaded the registration groups
        WebElement groupElement = new WebDriverWait(
                driver, Duration.ofSeconds(60)
        ).until(webDriver -> {

            WebElement dropdown = webDriver.findElement(groupDropdown);

            if (!dropdown.isEnabled()) {
                return null;
            }

            Select select = new Select(dropdown);

            boolean groupFound = select.getOptions().stream()
                    .anyMatch(option ->
                            option.getText().trim().equals("Do Not Use (2026)")
                                    && option.isEnabled()
                    );

            return groupFound ? dropdown : null;
        });

        // Select the required registration group
        Select groupSelect = new Select(groupElement);
        groupSelect.selectByVisibleText("Do Not Use (2026)");


        // Submit the completed registration form
        By createButton = By.id("register-submit");

        wait.until(ExpectedConditions.elementToBeClickable(createButton))
                .click();

        System.out.println("Create Account button clicked!");

        // Check the browser alert to confirm whether registration succeeded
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
