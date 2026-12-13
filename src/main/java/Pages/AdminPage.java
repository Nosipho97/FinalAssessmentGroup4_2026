
package Pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Locale;

public class AdminPage {

    private WebDriver driver;
    private WebDriverWait wait;

    public AdminPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(
                driver, Duration.ofSeconds(20)
        );
    }

    // Menu button
    private By menuButton = By.cssSelector(
            "button.user-pill"
    );

    // Admin Panel option
    private By adminPanelButton = By.xpath(
            "//button[contains(@class,'nav-dropdown-item')]"
                    + "[.//span[normalize-space()='Admin Panel']]"
    );

    // Users button inside Admin Panel sidebar
    private By usersButton = By.xpath(
            "//div[contains(@class,'admin-sidebar')]"
                    + "//nav//button[contains(normalize-space(.),'Users')]"
    );

    // Approvals button
    private By approvalsButton = By.xpath(
            "//button[contains(normalize-space(.),'Approvals')]"
    );

    // Approvals content container
    private By approvalsContainer = By.cssSelector(
            "#app-root > div > div.admin-main-content > div > div:nth-child(3)"
    );

    // Approvals table rows
    private By tableRows = By.cssSelector(
            "#app-root > div > div.admin-main-content > div > div:nth-child(3) > table > tbody > tr"
    );

    // Users table rows
    private By userRows = By.cssSelector(
            ".admin-container table tbody tr"
    );

    // Role dropdown in the fourth column
    private By roleDropdown = By.cssSelector(
            "td:nth-child(4) > select"
    );

    // Next page button
    private By nextButton = By.xpath(
            "//button[normalize-space()='Next']"
    );

    // Open Menu, then Admin Panel
    public void openAdminPanel() {

        // Wait for the page to finish loading
        wait.until(driver ->
                ((JavascriptExecutor) driver)
                        .executeScript("return document.readyState")
                        .equals("complete")
        );

        // Check that the Menu button is available
        WebElement menu = wait.until(
                ExpectedConditions.visibilityOfElementLocated(menuButton)
        );

        System.out.println("Menu button found!");

        // Scroll to Menu button
        ((JavascriptExecutor) driver)
                .executeScript(
                        "arguments[0].scrollIntoView({block:'center'});",
                        menu
                );

        // Click Menu
        wait.until(
                ExpectedConditions.elementToBeClickable(menuButton)
        ).click();

        System.out.println("Menu dropdown opened!");

        // Wait for Admin Panel option
        WebElement adminPanel = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        adminPanelButton
                )
        );

        // Click Admin Panel
        wait.until(
                ExpectedConditions.elementToBeClickable(adminPanel)
        ).click();

        System.out.println("Admin Panel option clicked!");

        // Confirm Approvals section is available
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        approvalsButton
                )
        );

        System.out.println("Admin Panel opened successfully!");
    }

    // Open Users section
    public void openManageUsers() {

        WebElement users = wait.until(
                ExpectedConditions.elementToBeClickable(usersButton)
        );

        users.click();

        System.out.println("Users section opened successfully!");

        wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector(".admin-container table")
                )
        );
    }

    // Open Approvals section
    public void openApprovals() {

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        approvalsButton
                )
        ).click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        approvalsContainer
                )
        );

        System.out.println("Approvals section opened successfully!");
    }

    // Get text from rows using a supplied locator
    private String getCurrentPageText(By rowsLocator) {

        List<WebElement> rows =
                driver.findElements(rowsLocator);

        StringBuilder pageText = new StringBuilder();

        for (WebElement row : rows) {
            pageText.append(row.getText()).append(" ");
        }

        return pageText.toString();
    }

    // Approve registered user - search all pages
    public void approveUser(String firstName) {

        openAdminPanel();
        openApprovals();

        String searchName = firstName.trim()
                .toLowerCase(Locale.ROOT);

        int pageNumber = 1;

        while (pageNumber <= 20) {

            System.out.println(
                    "\n========== CHECKING PAGE "
                            + pageNumber + " =========="
            );

            List<WebElement> rows =
                    driver.findElements(tableRows);

            System.out.println(
                    "Total rows on page " + pageNumber
                            + ": " + rows.size()
            );

            for (int i = 0; i < rows.size(); i++) {

                try {

                    WebElement row = rows.get(i);

                    String rowText = row.getText().trim();

                    System.out.println(
                            "Checking row " + (i + 1)
                                    + ": " + rowText
                    );

                    if (rowText.toLowerCase(Locale.ROOT)
                            .contains(searchName)) {

                        System.out.println(
                                "MATCH FOUND ON PAGE " + pageNumber
                        );

                        System.out.println(
                                "Matching user details: " + rowText
                        );

                        WebElement approveButton =
                                row.findElement(
                                        By.xpath(
                                                ".//button[contains("
                                                        + "normalize-space(.),"
                                                        + "'Approve')]"
                                        )
                                );

                        ((JavascriptExecutor) driver)
                                .executeScript(
                                        "arguments[0].scrollIntoView("
                                                + "{block:'center'});",
                                        approveButton
                                );

                        wait.until(
                                ExpectedConditions.elementToBeClickable(
                                        approveButton
                                )
                        ).click();

                        System.out.println(
                                "User approved successfully: "
                                        + firstName
                        );

                        return;
                    }

                } catch (StaleElementReferenceException e) {

                    System.out.println(
                            "Table refreshed. Reading current page again."
                    );

                    break;
                }
            }

            System.out.println(
                    firstName + " was not found on page "
                            + pageNumber
            );

            List<WebElement> nextButtons =
                    driver.findElements(nextButton);

            if (nextButtons.isEmpty()) {

                System.out.println(
                        "Next button not available. "
                                + "Reached the last page."
                );

                break;
            }

            WebElement next = nextButtons.get(0);

            if (!next.isEnabled()
                    || next.getAttribute("disabled") != null
                    || "true".equals(
                    next.getAttribute("aria-disabled"))) {

                System.out.println(
                        "Next button is disabled. "
                                + "All pending approval pages checked."
                );

                break;
            }

            String previousPageText =
                    getCurrentPageText(tableRows);

            // Scroll the Next button into view
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block: 'center'});",
                    next
            );

// Wait until the button is visible
            wait.until(ExpectedConditions.visibilityOf(next));

// Click Next without the floating button intercepting the click
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].click();",
                    next
            );

            System.out.println("Next page clicked successfully!");

            try {

                wait.until(driver ->
                        !getCurrentPageText(tableRows)
                                .equals(previousPageText)
                );

            } catch (Exception e) {

                System.out.println(
                        "The Approvals page did not change after clicking Next."
                );

                break;
            }

            pageNumber++;
        }

        throw new RuntimeException(
                "User '" + firstName
                        + "' was not found on any pending approval page."
        );
    }

    // Promote user to Admin
    public void promoteUserToAdmin(String email) {

        openManageUsers();

        String searchEmail = email.trim()
                .toLowerCase(Locale.ROOT);

        for (int page = 1; page <= 20; page++) {

            System.out.println(
                    "\n========== CHECKING USERS PAGE "
                            + page + " =========="
            );

            List<WebElement> rows =
                    driver.findElements(userRows);

            System.out.println(
                    "Total users found: " + rows.size()
            );

            for (WebElement row : rows) {

                try {

                    String rowText = row.getText().trim();

                    System.out.println(
                            "Checking user: " + rowText
                    );

                    if (rowText.toLowerCase(Locale.ROOT)
                            .contains(searchEmail)) {

                        System.out.println(
                                "User found: " + email
                        );

                        // Find role dropdown in column 4
                        WebElement dropdown =
                                row.findElement(roleDropdown);

                        wait.until(
                                ExpectedConditions.visibilityOf(
                                        dropdown
                                )
                        );

                        Select roleSelect =
                                new Select(dropdown);

                        System.out.println("Available roles:");

                        for (WebElement option :
                                roleSelect.getOptions()) {

                            System.out.println(
                                    option.getText()
                                            + " | "
                                            + option.getAttribute("value")
                            );
                        }

                        // Select Admin
                        roleSelect.selectByValue("admin");

                        System.out.println(
                                "Admin role selected for: " + email
                        );

                        // First confirmation alert
                        Alert confirmationAlert = wait.until(
                                ExpectedConditions.alertIsPresent()
                        );

                        String confirmationMessage =
                                confirmationAlert.getText();

                        System.out.println(
                                "Confirmation message: "
                                        + confirmationMessage
                        );

                        confirmationAlert.accept();

                        System.out.println(
                                "Admin role change confirmation accepted!"
                        );

                        // Second success alert
                        Alert successAlert = wait.until(
                                ExpectedConditions.alertIsPresent()
                        );

                        String successMessage =
                                successAlert.getText();

                        System.out.println(
                                "Success message: " + successMessage
                        );

                        successAlert.accept();

                        System.out.println(
                                "Success alert accepted!"
                        );

                        // Wait until alerts are closed
                        wait.until(
                                ExpectedConditions.not(
                                        ExpectedConditions.alertIsPresent()
                                )
                        );

                        // Verify updated role
                        wait.until(driver -> {

                            List<WebElement> updatedRows =
                                    driver.findElements(userRows);

                            for (WebElement updatedRow : updatedRows) {

                                if (updatedRow.getText()
                                        .toLowerCase(Locale.ROOT)
                                        .contains(searchEmail)) {

                                    WebElement updatedDropdown =
                                            updatedRow.findElement(
                                                    roleDropdown
                                            );

                                    Select updatedRoleSelect =
                                            new Select(updatedDropdown);

                                    String updatedRole =
                                            updatedRoleSelect
                                                    .getFirstSelectedOption()
                                                    .getAttribute("value");

                                    return "admin".equalsIgnoreCase(
                                            updatedRole
                                    );
                                }
                            }

                            return false;
                        });

                        System.out.println(
                                "SUCCESS: User promoted to Admin and verified: "
                                        + email
                        );

                        return;
                    }

                } catch (StaleElementReferenceException e) {

                    System.out.println(
                            "User table refreshed. Reloading current page."
                    );

                    break;
                }
            }

            // Check next Users page
            List<WebElement> nextButtons =
                    driver.findElements(nextButton);

            if (nextButtons.isEmpty()) {

                System.out.println(
                        "Next button not found. Reached the last Users page."
                );

                break;
            }

            WebElement next = nextButtons.get(0);

            if (!next.isEnabled()
                    || next.getAttribute("disabled") != null
                    || "true".equals(
                    next.getAttribute("aria-disabled"))) {

                System.out.println(
                        "Reached the last Users page."
                );

                break;
            }

            String previousPageText =
                    getCurrentPageText(userRows);

            // Scroll the Next button into view
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block: 'center'});",
                    next
            );

// Wait until the button is visible
            wait.until(ExpectedConditions.visibilityOf(next));

// Click Next without the floating button intercepting the click
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].click();",
                    next
            );

            System.out.println("Next page clicked successfully!");

            try {

                wait.until(driver ->
                        !getCurrentPageText(userRows)
                                .equals(previousPageText)
                );

            } catch (Exception e) {

                System.out.println(
                        "The Users page did not change after clicking Next."
                );

                break;
            }
        }

        throw new RuntimeException(
                "Could not find user to promote: " + email
        );
    }
}
