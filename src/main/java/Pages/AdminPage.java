
package Pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.StaleElementReferenceException;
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
    private By menuButton = By.cssSelector("button.user-pill");

    // Admin Panel option
    private By adminPanelButton = By.xpath(
            "//button[contains(@class,'nav-dropdown-item')]"
                    + "[.//span[normalize-space()='Admin Panel']]"
    );

    // Users button inside the Admin Panel sidebar
    private By usersButton = By.xpath(
            "//div[contains(@class,'admin-sidebar')]"
                    + "//nav//button[contains(normalize-space(.),'Users')]"
    );

    // Approvals button
    private By approvalsButton = By.xpath(
            "//button[contains(normalize-space(.),'Approvals')]"
    );

    // Approvals table
    private By tableRows = By.cssSelector(
            ".admin-container tr"
    );

    // Next page button
    private By nextButton = By.xpath(
            "//button[normalize-space()='Next']"
    );

    // Open Menu, then Admin Panel
    public void openAdminPanel() {

        wait.until(
                ExpectedConditions.elementToBeClickable(menuButton)
        ).click();

        System.out.println("Menu dropdown opened!");

        wait.until(
                ExpectedConditions.elementToBeClickable(adminPanelButton)
        ).click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        approvalsButton
                )
        );

        System.out.println("Admin Panel opened successfully!");
    }

    // Open Users section inside Admin Panel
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

    // Open Approvals
    public void openApprovals() {

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        approvalsButton
                )
        ).click();

        wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector(".admin-container")
                )
        );

        System.out.println("Approvals section opened successfully!");
    }

    // Get text from all rows on the current page
    private String getCurrentPageText() {

        List<WebElement> rows = driver.findElements(tableRows);

        StringBuilder pageText = new StringBuilder();

        for (WebElement row : rows) {
            pageText.append(row.getText()).append(" ");
        }

        return pageText.toString();
    }

    // Approve registered user - search ALL pages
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

            // Get every row on the current page
            List<WebElement> rows = driver.findElements(tableRows);

            System.out.println(
                    "Total rows on page " + pageNumber
                            + ": " + rows.size()
            );

            // Search every row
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

                        // Find Approve button in the matching row
                        WebElement approveButton = row.findElement(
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

            // User was not found on this page
            System.out.println(
                    firstName + " was not found on page "
                            + pageNumber
            );

            // Find Next button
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

            // Check if Next is disabled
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

            // Save current page contents
            String previousPageText = getCurrentPageText();

            // Click Next
            next.click();

            // Wait for the next page's rows to load
            try {

                wait.until(driver -> {

                    String newPageText = getCurrentPageText();

                    return !newPageText.equals(previousPageText);
                });

            } catch (Exception e) {

                System.out.println(
                        "The page did not change after clicking Next."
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

        By userRows = By.cssSelector(
                ".admin-container table tbody tr"
        );

        for (int page = 1; page <= 20; page++) {

            System.out.println("Checking Users page: " + page);

            List<WebElement> rows = driver.findElements(userRows);

            for (WebElement row : rows) {

                try {

                    String rowText = row.getText();

                    if (rowText.toLowerCase(Locale.ROOT)
                            .contains(email.toLowerCase(Locale.ROOT))) {

                        System.out.println("User found: " + rowText);

                        // Find ALL dropdowns in the matching user row
                        List<WebElement> dropdowns = row.findElements(
                                By.cssSelector("select")
                        );

                        System.out.println(
                                "Dropdowns found in user row: "
                                        + dropdowns.size()
                        );

                        // Identify the role dropdown
                        // It contains User, Admin and Instructor options
                        WebElement roleDropdown = null;

                        for (WebElement dropdown : dropdowns) {

                            Select select = new Select(dropdown);

                            List<WebElement> options =
                                    select.getOptions();

                            boolean hasUser = false;
                            boolean hasAdmin = false;
                            boolean hasInstructor = false;

                            System.out.println(
                                    "Checking dropdown options:"
                            );

                            for (WebElement option : options) {

                                String value =
                                        option.getAttribute("value");

                                String optionText =
                                        option.getText();

                                System.out.println(
                                        optionText + " | " + value
                                );

                                if ("user".equals(value)) {
                                    hasUser = true;
                                }

                                if ("admin".equals(value)) {
                                    hasAdmin = true;
                                }

                                if ("instructor".equals(value)) {
                                    hasInstructor = true;
                                }
                            }

                            // This is the correct role dropdown
                            if (hasUser && hasAdmin && hasInstructor) {

                                roleDropdown = dropdown;

                                System.out.println(
                                        "Correct role dropdown found!"
                                );

                                break;
                            }
                        }

                        // Stop if role dropdown was not found
                        if (roleDropdown == null) {

                            throw new RuntimeException(
                                    "Could not find the User/Admin/"
                                            + "Instructor role dropdown."
                            );
                        }

                        // Select Admin
                        Select roleSelect = new Select(roleDropdown);

                        roleSelect.selectByValue("admin");

                        System.out.println(
                                "Admin role selected for: " + email
                        );

                        // Verify selected role
                        String selectedRole = roleSelect
                                .getFirstSelectedOption()
                                .getAttribute("value");

                        if (!"admin".equals(selectedRole)) {

                            throw new RuntimeException(
                                    "Admin role was not selected successfully."
                            );
                        }

                        System.out.println(
                                "Role successfully verified as Admin!"
                        );

                        // Wait briefly for the page to process the change
                        WebElement finalRoleDropdown = roleDropdown;
                        wait.until(driver -> {

                            try {

                                String currentRole = new Select(
                                        finalRoleDropdown
                                ).getFirstSelectedOption()
                                        .getAttribute("value");

                                return "admin".equals(currentRole);

                            } catch (Exception e) {
                                return false;
                            }
                        });

                        System.out.println(
                                "Admin role selection completed for: "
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

            // Go to next page if user was not found
            List<WebElement> nextButtons =
                    driver.findElements(nextButton);

            if (nextButtons.isEmpty()
                    || !nextButtons.get(0).isEnabled()
                    || nextButtons.get(0).getAttribute("disabled") != null) {

                break;
            }

            String previousPageText = getCurrentPageText();

            nextButtons.get(0).click();

            wait.until(d ->
                    !getCurrentPageText().equals(previousPageText)
            );
        }

        throw new RuntimeException(
                "Could not find user to promote: " + email
        );
    }
}
