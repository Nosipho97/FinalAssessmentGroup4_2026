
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

        // Generate unique user details
        String firstName = TestData.randomFirstName();
        String lastName = TestData.randomLastName();
        String newEmail = TestData.randomEmail(firstName);
        String newPassword = TestData.randomPassword();

        System.out.println("===== RANDOM USER DETAILS =====");
        System.out.println("First Name: " + firstName);
        System.out.println("Last Name: " + lastName);
        System.out.println("Email: " + newEmail);
        System.out.println("================================");

        RegistrationPage registration =
                new RegistrationPage(driver);

        LoginPage login =
                new LoginPage(driver);

        AdminPage admin =
                new AdminPage(driver);

        try {

            // STEP 1: Register a new user
            registration.openWebsite();

            registration.registerUser(
                    firstName,
                    lastName,
                    newEmail,
                    newPassword
            );

            System.out.println(
                    "New user registration completed!"
            );

            shot(
                    "REGISTRATION",
                    "New user registered successfully"
            );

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

            // STEP 2: Login using existing administrator
            boolean adminLoginSuccessful = login.login(
                    TestData.ADMIN_EMAIL,
                    TestData.ADMIN_PASSWORD
            );

            if (!adminLoginSuccessful) {
                throw new RuntimeException(
                        "Administrator login failed. Cannot continue with approval."
                );
            }

            System.out.println("Administrator login successful!");

            shot(
                    "ADMIN_LOGIN",
                    "Existing administrator logged in successfully"
            );

            // STEP 3: Approve newly registered user
            admin.approveUser(firstName);

            shot(
                    "APPROVED",
                    "New user approved"
            );

            // STEP 4: Promote new user to Admin
            admin.promoteUserToAdmin(newEmail);

            shot(
                    "PROMOTED",
                    "New user promoted to Admin"
            );

            // STEP 5: Logout existing administrator
            login.logout();

            shot(
                    "ADMIN_LOGOUT",
                    "Existing administrator logged out"
            );

            // STEP 6: Login using newly promoted user's credentials
            login.login(
                    newEmail,
                    newPassword
            );

            shot(
                    "USER_LOGIN",
                    "Newly promoted user logged in"
            );

            // STEP 7: Verify newly logged-in user's identity

            login.verifyLoggedInUser(
                    newEmail,
                    firstName,
                    lastName
            );
            shot(
                    "",
                    "New user identity should be verified"

            );


            // STEP 8: Verify Admin Panel access

            login.verifyAdminAccess();
            shot(
                    "",
                    "New user should have administrator access"

            );


            shot(
                    "ADMIN_VERIFIED",
                    "New user's identity and Admin access verified"
            );

            // Update database record with Admin role
            DatabaseHelper.saveUser(
                    firstName,
                    lastName,
                    newEmail,
                    newPassword,
                    TestData.GROUP,
                    "admin",
                    displayDate
            );

            // Display database records
            DatabaseHelper.printAllUsers();

            System.out.println(
                    "========================================"
            );

            System.out.println(
                    "ASSESSMENT COMPLETED SUCCESSFULLY!"
            );

            System.out.println(
                    "New Admin User: " + newEmail
            );

            System.out.println(
                    "========================================"
            );

        } catch (Exception e) {

            test.fail(
                    "Assessment failed: " + e.getMessage()
            );

            shot(
                    "FAILED",
                    "Assessment failed"
            );

            throw e;
        }
    }
}