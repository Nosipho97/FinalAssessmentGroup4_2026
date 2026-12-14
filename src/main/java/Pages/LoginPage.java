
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


    public boolean login(String email, String password) {

        try {


            if (driver.findElements(emailField).isEmpty()
                    || !driver.findElement(emailField).isDisplayed()) {

                wait.until(
                        ExpectedConditions.elementToBeClickable(loginToggle)
                ).click();

                System.out.println("Login form opened.");
            }


            WebElement emailInput = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(emailField)
            );

            emailInput.clear();
            emailInput.sendKeys(email);


            WebElement passwordInput = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(passwordField)
            );

            passwordInput.clear();
            passwordInput.sendKeys(password);


            wait.until(
                    ExpectedConditions.elementToBeClickable(loginButton)
            ).click();


            wait.until(driver ->
                    driver.findElements(emailField).isEmpty()
                            || !driver.findElement(emailField).isDisplayed()
            );


            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(menuButton)
            );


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


        Alert alert = wait.until(
                ExpectedConditions.alertIsPresent()
        );

        System.out.println(
                "Logout confirmation: " + alert.getText()
        );

        alert.accept();

        System.out.println("Logout confirmation accepted!");


        wait.until(
                ExpectedConditions.visibilityOfElementLocated(loginToggle)
        );

        System.out.println("Logout successful!");
    }


    public void verifyLoggedInUser(
            String email,
            String firstName,
            String lastName
    ) {


        wait.until(
                ExpectedConditions.elementToBeClickable(menuButton)
        ).click();

        System.out.println("User menu clicked.");


        WebElement profileButton = wait.until(
                ExpectedConditions.elementToBeClickable(myProfileButton)
        );


        profileButton.click();

        System.out.println("My Profile opened.");

        System.out.println("My Profile opened.");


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
