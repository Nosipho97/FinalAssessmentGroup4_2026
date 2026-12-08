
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
    private By menuButton = By.xpath(
            "//*[@id='app-root']/nav/div[1]/div[3]/div/button"
    );

    private By loginToggle = By.xpath(
            "//button[contains(@class,'user-pill')]"
                    + "[.//span[normalize-space()='Login']]"
    );

    private By myProfileButton = By.xpath(
            "//button[contains(@class,'nav-dropdown-item')]"
                    + "[.//span[normalize-space()='My Profile']]"
    );

    private By logoutButton = By.xpath(
            "//button[contains(@class,'nav-dropdown-item')]"
                    + "[.//span[normalize-space()='Logout']]"
    );

    private By backToWebsiteButton = By.xpath(
            "//button[normalize-space()='← Back to Website']"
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

            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(emailField)
            ).clear();

            driver.findElement(emailField).sendKeys(email);

            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(passwordField)
            ).clear();

            driver.findElement(passwordField).sendKeys(password);

            wait.until(
                    ExpectedConditions.elementToBeClickable(loginButton)
            ).click();

            System.out.println("Login button clicked.");

            // Check for a JavaScript error or confirmation alert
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

            // Check whether the logged-in menu appears
            try {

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

            } catch (org.openqa.selenium.TimeoutException e) {

                // Diagnostic information for GitHub Actions
                System.out.println("\n========== LOGIN DIAGNOSTICS ==========");

                System.out.println(
                        "Current URL: " + driver.getCurrentUrl()
                );

                System.out.println(
                        "Menu buttons found: "
                                + driver.findElements(menuButton).size()
                );

                System.out.println(
                        "Page content: "
                                + driver.findElement(By.tagName("body")).getText()
                );

                System.out.println(
                        "========================================"
                );

                return false;
            }

        } catch (Exception e) {

            System.out.println(
                    "Login failed: " + e.getMessage()
            );

            return false;
        }
    }

    // Logout from the application
    public void logout() {

        wait.until(driver ->
                ((org.openqa.selenium.JavascriptExecutor) driver)
                        .executeScript("return document.readyState")
                        .equals("complete")
        );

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

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        menuButton
                )
        ).click();

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        logoutButton
                )
        ).click();

        // Accept logout confirmation if displayed
        try {

            Alert alert = new WebDriverWait(
                    driver, Duration.ofSeconds(5)
            ).until(ExpectedConditions.alertIsPresent());

            System.out.println(
                    "Logout message: " + alert.getText()
            );

            alert.accept();

        } catch (org.openqa.selenium.TimeoutException e) {

            System.out.println(
                    "No logout confirmation alert appeared."
            );
        }

        // Return to the login form
        wait.until(
                ExpectedConditions.elementToBeClickable(
                        loginToggle
                )
        ).click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        emailField
                )
        );

        System.out.println("Logout successful!");
    }

    // Verify the logged-in user's profile details
    public void verifyLoggedInUser(
            String email,
            String firstName,
            String lastName
    ) {

        wait.until(
                ExpectedConditions.elementToBeClickable(menuButton)
        ).click();

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        myProfileButton
                )
        ).click();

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

        // Return to the website if currently inside Admin Panel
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

        wait.until(
                ExpectedConditions.elementToBeClickable(menuButton)
        ).click();

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        adminPanelButton
                )
        ).click();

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
