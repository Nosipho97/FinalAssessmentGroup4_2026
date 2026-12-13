
package Pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {

    private WebDriver driver;
    private WebDriverWait wait;

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(
                driver, Duration.ofSeconds(20)
        );
    }

    private By emailField = By.id("login-email");
    private By passwordField = By.id("login-password");
    private By loginButton = By.id("login-submit");

    // Logged-in menu button
    private By menuButton = By.cssSelector(
            "button.user-pill"
    );

    private By loginToggle = By.xpath(
            "//button[contains(@class,'user-pill')]"
                    + "[.//span[normalize-space()='Login']]"
    );

    private By myProfileButton = By.xpath(
            "//button[contains(normalize-space(.),'My Profile')]"
    );

    private By logoutButton = By.xpath(
            "//button[contains(@class,'nav-dropdown-item')]"
                    + "[.//span[normalize-space()='Logout']]"
    );

    private By backToWebsiteButton = By.xpath(
            "//button[contains(normalize-space(.),'Back to Website')]"
    );

    private By adminPanelButton = By.xpath(
            "//button[contains(@class,'nav-dropdown-item')]"
                    + "[.//span[normalize-space()='Admin Panel']]"
    );

    private By approvalsButton = By.xpath(
            "//button[contains(normalize-space(.),'Approvals')]"
    );

    // Login using supplied credentials
    public boolean login(String email, String password) {

        try {

            // Open Login form if it is not already visible
            if (driver.findElements(emailField).isEmpty()
                    || !driver.findElement(emailField).isDisplayed()) {

                wait.until(
                        ExpectedConditions.elementToBeClickable(loginToggle)
                ).click();

                System.out.println("Login form opened.");
            }

            // Enter email
            WebElement emailInput = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(emailField)
            );

            emailInput.clear();
            emailInput.sendKeys(email);

            // Enter password
            WebElement passwordInput = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(passwordField)
            );

            passwordInput.clear();
            passwordInput.sendKeys(password);

            // Click Login
            wait.until(
                    ExpectedConditions.elementToBeClickable(loginButton)
            ).click();

            // Wait for login processing to finish
            wait.until(driver ->
                    driver.findElements(emailField).isEmpty()
                            || !driver.findElement(emailField).isDisplayed()
            );

// Wait for the logged-in menu to appear
            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(menuButton)
            );

            // Check for login error alert
            try {

                WebDriverWait alertWait = new WebDriverWait(
                        driver, Duration.ofSeconds(3)
                );

                Alert alert = alertWait.until(
                        ExpectedConditions.alertIsPresent()
                );

                System.out.println(
                        "Login alert: " + alert.getText()
                );

                alert.accept();

                return false;

            } catch (org.openqa.selenium.TimeoutException e) {

                System.out.println(
                        "No login error alert appeared."
                );
            }

            // Verify successful login
            WebElement menu = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            menuButton
                    )
            );

            System.out.println("Login successful!");

            System.out.println(
                    "Menu button text: " + menu.getText()
            );

            System.out.println(
                    "Menu button enabled: " + menu.isEnabled()
            );

            return true;

        } catch (Exception e) {

            System.out.println(
                    "Login failed: " + e.getMessage()
            );

            return false;
        }
    }

    // Logout from the application
    public void logout() {

        // Step 1: Return from Admin Panel to Website
        wait.until(
                ExpectedConditions.elementToBeClickable(
                        backToWebsiteButton
                )
        ).click();

        System.out.println("Back to Website button clicked!");

        // Step 2: Open Menu
        wait.until(
                ExpectedConditions.elementToBeClickable(menuButton)
        ).click();

        System.out.println("Menu dropdown opened!");

        // Step 3: Click Logout
        wait.until(
                ExpectedConditions.elementToBeClickable(logoutButton)
        ).click();

        System.out.println("Logout button clicked!");

        // Step 4: Accept logout confirmation alert
        Alert alert = wait.until(
                ExpectedConditions.alertIsPresent()
        );

        System.out.println(
                "Logout confirmation: " + alert.getText()
        );

        alert.accept();

        System.out.println("Logout confirmation accepted!");

        // Step 5: Verify logout
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(loginToggle)
        );

        System.out.println("Logout successful!");
    }

    // Verify the logged-in user's profile details
    public void verifyLoggedInUser(
            String email,
            String firstName,
            String lastName
    ) {

        // Wait for logged-in Menu button
        wait.until(
                ExpectedConditions.elementToBeClickable(menuButton)
        ).click();

        System.out.println("User menu clicked.");

// Wait for My Profile option
        WebElement profileButton = wait.until(
                ExpectedConditions.elementToBeClickable(myProfileButton)
        );

// Click My Profile
        profileButton.click();

        System.out.println("My Profile opened.");

        System.out.println("My Profile opened.");

        // Verify user details
        wait.until(driver -> {

            String pageText = driver.findElement(
                    By.tagName("body")
            ).getText().toLowerCase();

            return pageText.contains(email.toLowerCase())
                    || pageText.contains(
                    (firstName + " " + lastName).toLowerCase()
            );
        });

        System.out.println(
                "User profile verified successfully: " + email
        );
    }

    // Verify that the logged-in user has admin access
    public void verifyAdminAccess() {

        // Return to Website if currently inside Admin Panel
        if (!driver.findElements(backToWebsiteButton).isEmpty()) {

            wait.until(
                    ExpectedConditions.elementToBeClickable(
                            backToWebsiteButton
                    )
            ).click();

            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            menuButton
                    )
            );
        }

        // Open Menu
        wait.until(
                ExpectedConditions.elementToBeClickable(menuButton)
        ).click();

        // Open Admin Panel
        wait.until(
                ExpectedConditions.elementToBeClickable(
                        adminPanelButton
                )
        ).click();

        // Verify Approvals section
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        approvalsButton
                )
        );

        System.out.println(
                "Admin access verified successfully!"
        );
    }
}
