
package tests;

import Base.BaseTest;
import Pages.RegistrationPage;
import Pages.LoginPage;
import Pages.AdminPage;
import Utilities.TestData;
import Utilities.DatabaseHelper;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FinalAssessmentTests extends BaseTest {

    @Test
    public void finalAssessment() throws Exception {

        String displayDate = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        );

        // Generate new user details
        String firstName = TestData.randomFirstName();
        String lastName = TestData.randomLastName();
        String newEmail = TestData.randomEmail(firstName);
        String newPassword = TestData.randomPassword();

        System.out.println("===== RANDOM USER DETAILS =====");
        System.out.println("First Name: " + firstName);
        System.out.println("Last Name: " + lastName);
        System.out.println("Email: " + newEmail);
        System.out.println("================================");

        RegistrationPage registration = new RegistrationPage(driver);
        LoginPage login = new LoginPage(driver);
        AdminPage admin = new AdminPage(driver);

        try {

            //  Register a new user
            registration.openWebsite();

            registration.registerUser(
                    firstName,
                    lastName,
                    newEmail,
                    newPassword
            );

            System.out.println("New user registration completed!");

            shot("REGISTRATION", "New user registered successfully");

            // Save registered user details
            DatabaseHelper.saveUser(
                    firstName,
                    lastName,
                    newEmail,
                    newPassword,
                    TestData.GROUP,
                    "user",
                    displayDate
            );

            // Login as administrator
            // Registration automatically redirects to login page.
            login.login(
                    TestData.ADMIN_EMAIL,
                    TestData.ADMIN_PASSWORD
            );

            shot("ADMIN_LOGIN", "Administrator logged in");

            // Approve the newly registered user
            admin.approveUser(firstName);

            shot("APPROVED", "New user approved");

            // Promote the new user to administrator
            admin.promoteUserToAdmin(newEmail);

            shot("PROMOTED", "New user promoted to Admin");

            //  Logout administrator
            login.logout();

            //  Login as newly promoted user
            // The login page should be displayed after logout.
            login.login(
                    newEmail,
                    newPassword
            );

            shot("USER_LOGIN", "Newly promoted user logged in");

            //  Verify dashboard access
            String pageSource = driver.getPageSource().toLowerCase();
            String currentUrl = driver.getCurrentUrl().toLowerCase();

            assertTrue(
                    currentUrl.contains("dashboard")
                            || pageSource.contains("dashboard"),
                    "User should access the dashboard"
            );

            //  Verify administrator access
            assertTrue(
                    pageSource.contains("admin")
                            || pageSource.contains("users")
                            || pageSource.contains("approve"),
                    "New user should have administrator access"
            );

            shot("ADMIN_VERIFIED", "Administrator access verified");

            // Update database record
            DatabaseHelper.saveUser(
                    firstName,
                    lastName,
                    newEmail,
                    newPassword,
                    TestData.GROUP,
                    "admin",
                    displayDate
            );

            //  Display database records
            DatabaseHelper.printAllUsers();

            System.out.println(
                    "ASSESSMENT COMPLETED SUCCESSFULLY!"
            );

        } catch (Exception e) {

            test.fail("Assessment failed: " + e.getMessage());

            shot("FAILED", "Assessment failed");

            throw e;
        }
    }
}
