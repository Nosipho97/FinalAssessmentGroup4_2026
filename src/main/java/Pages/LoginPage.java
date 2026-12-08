
package Pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Locale;

public class LoginPage {

    private WebDriver driver;
    private WebDriverWait wait;

    private By emailField = By.id("login-email");
    private By passwordField = By.id("login-password");
    private By loginButton = By.id("login-submit");

    // Locators used to open the profile menu and access its options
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

    // Navigation options used when returning from the admin or profile pages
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

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // Enters the user's details and checks whether the login was successful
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

            // Check whether the application displays a login error alert
            try {
                WebDriverWait alertWait = new WebDriverWait(
                        driver,
                        Duration.ofSeconds(3)
                );

                Alert alert = alertWait.until(
                        ExpectedConditions.alertIsPresent()
                );

                System.out.println("Login alert: " + alert.getText());
                alert.accept();

                return false;

            } catch (org.openqa.selenium.TimeoutException e) {
                System.out.println("No login error alert appeared.");
            }

            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(menuButton)
            );

            System.out.println("Login successful!");
            return true;

        } catch (Exception e) {
            System.out.println("Login failed: " + e.getMessage());
            return false;
        }
    }

    // Logs out the current user and opens the login form again
    public boolean logout() {

        try {
            wait.until(driver ->
                    ((JavascriptExecutor) driver)
                            .executeScript("return document.readyState")
                            .equals("complete")
            );

            wait.until(
                    ExpectedConditions.elementToBeClickable(backToWebsiteButton)
            ).click();

            System.out.println("Back to Website clicked successfully.");

            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(menuButton)
            );

            System.out.println("Main website loaded.");

            wait.until(
                    ExpectedConditions.elementToBeClickable(menuButton)
            ).click();

            System.out.println("Profile menu opened successfully.");

            wait.until(
                    ExpectedConditions.elementToBeClickable(logoutButton)
            ).click();

            System.out.println("Logout button clicked successfully.");

            Alert alert = wait.until(
                    ExpectedConditions.alertIsPresent()
            );

            System.out.println("Logout confirmation: " + alert.getText());
            alert.accept();

            System.out.println("Logout confirmation accepted successfully.");

            wait.until(
                    ExpectedConditions.elementToBeClickable(loginToggle)
            ).click();

            System.out.println("Login option clicked successfully.");

            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(emailField)
            );

            System.out.println("Logout successful!");
            System.out.println("Login form is now visible.");

            return true;

        } catch (Exception e) {
            System.out.println("Logout failed: " + e.getMessage());
            return false;
        }
    }

    // Opens My Profile and checks that the correct user's details are displayed
    public boolean verifyLoggedInUser(
            String email,
            String firstName,
            String lastName
    ) {

        try {
            wait.until(
                    ExpectedConditions.elementToBeClickable(menuButton)
            ).click();

            System.out.println("Profile menu opened.");

            wait.until(
                    ExpectedConditions.elementToBeClickable(myProfileButton)
            ).click();

            System.out.println("My Profile opened.");

            String expectedEmail = email
                    .toLowerCase(Locale.ROOT)
                    .trim();

            String expectedName = (firstName + " " + lastName)
                    .toLowerCase(Locale.ROOT)
                    .trim();

            // Wait until the expected email or full name appears on the page
            wait.until(driver -> {

                String pageText = driver.findElement(By.tagName("body"))
                        .getText()
                        .toLowerCase(Locale.ROOT)
                        .replaceAll("\\s+", " ")
                        .trim();

                return pageText.contains(expectedEmail)
                        || pageText.contains(expectedName);
            });

            System.out.println("SUCCESS: New user identity verified!");
            System.out.println("Email: " + email);
            System.out.println("Name: " + firstName + " " + lastName);

            return true;

        } catch (org.openqa.selenium.TimeoutException e) {

            String pageText = driver.findElement(By.tagName("body")).getText();

            System.out.println("Profile details did not load in time.");
            System.out.println("Final profile page text: " + pageText);

            return false;

        } catch (Exception e) {
            System.out.println("Profile verification failed: " + e.getMessage());
            return false;
        }
    }


    // Returns to the website and checks whether the logged-in user can open Admin Panel
    public boolean verifyAdminAccess() {

        try {
            // Return to the main website from My Profile or another page
            if (!driver.findElements(backToWebsiteButton).isEmpty()) {

                wait.until(
                        ExpectedConditions.elementToBeClickable(backToWebsiteButton)
                ).click();

                System.out.println("Returned to the main website.");

                wait.until(
                        ExpectedConditions.visibilityOfElementLocated(menuButton)
                );
            }

            // Open the profile menu
            wait.until(
                    ExpectedConditions.elementToBeClickable(menuButton)
            ).click();

            System.out.println("Profile menu opened.");

            // Check whether Admin Panel is available
            WebElement adminOption = wait.until(
                    ExpectedConditions.elementToBeClickable(adminPanelButton)
            );

            adminOption.click();

            System.out.println("Admin Panel opened successfully.");

            // Confirm that the Admin Panel has loaded
            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(approvalsButton)
            );

            System.out.println("Admin access verified successfully!");

            return true;

        } catch (Exception e) {

            System.out.println(
                    "Admin access verification failed: " + e.getMessage()
            );

            return false;
        }
    }

}
