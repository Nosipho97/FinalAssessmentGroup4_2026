
package tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.github.javafaker.Faker;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import Utilities.ExtentReportManager;

import java.security.SecureRandom;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

public class ApiTests {

    private static final String BASE_URI =
            "https://www.ndosiautomation.co.za/APIDEV";

    private static final String GROUP_ID =
            "02215ab2-c57b-43e0-89f8-7538977ffda3";

    private static final Faker FAKER = new Faker();
    private static final SecureRandom RANDOM = new SecureRandom();

    private static final String PASSWORD_CHARACTERS =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%";

    private ExtentReports extent;
    private ExtentTest test;

    @Test
    public void testRegisterApprovePromoteAndLogin() {

        // Use the existing ExtentReports manager.
        extent = ExtentReportManager.getInstance();

        test = extent.createTest(
                "API Test - Register, Approve, Promote and Login"
        );

        test.assignCategory("API Testing");
        test.info("Starting automated API test workflow.");

        try {
            RestAssured.baseURI = BASE_URI;

            // Generate unique user details.
            String firstName = FAKER.name().firstName();
            String lastName = FAKER.name().lastName();

            String uniqueId = UUID.randomUUID()
                    .toString()
                    .replace("-", "");

            String email = firstName.toLowerCase()
                    .replaceAll("[^a-z0-9]", "")
                    + uniqueId.substring(0, 12) + "@gmail.com";

            String password = generatePassword();

            test.info("Generated test user details.");
            test.info("First name: " + firstName);
            test.info("Last name: " + lastName);
            test.info("Email: " + email);
            test.info("Password: generated automatically and hidden.");
            test.info("Registration group: Do Not Use.");

            System.out.println("\n========== GENERATED TEST USER ==========");
            System.out.println("First name: " + firstName);
            System.out.println("Last name: " + lastName);
            System.out.println("Email: " + email);
            System.out.println("Password: generated automatically (hidden)");
            System.out.println("Group: Do Not Use");
            System.out.println("==========================================\n");

            // STEP 1: Admin login.
            test.info("STEP 1: Login using the existing Admin account.");

            String adminEmail =
                    requiredEnvironmentVariable("ADMIN_EMAIL");

            String adminPassword =
                    requiredEnvironmentVariable("ADMIN_PASSWORD");

            Response adminLoginResponse =
                    login(adminEmail, adminPassword);

            logResponse("Admin Login", adminLoginResponse);

            checkStatus(
                    "Admin login",
                    200,
                    adminLoginResponse.statusCode()
            );

            checkCondition(
                    "Admin login success response",
                    adminLoginResponse.jsonPath().getBoolean("success")
            );

            String adminToken =
                    adminLoginResponse.jsonPath().getString("data.token");

            checkCondition(
                    "Admin authentication token returned",
                    adminToken != null && !adminToken.isBlank()
            );

            // STEP 2: Register a new user.
            test.info("STEP 2: Register a new automatically generated user.");

            Map<String, Object> registrationBody = Map.of(
                    "firstName", firstName,
                    "lastName", lastName,
                    "email", email,
                    "password", password,
                    "confirmPassword", password,
                    "groupId", GROUP_ID
            );

            Response registrationResponse = given()
                    .header("Content-Type", "application/json")
                    .body(registrationBody)
                    .when()
                    .post("/register")
                    .then()
                    .extract()
                    .response();

            logResponse("User Registration", registrationResponse);

            checkStatus(
                    "User registration",
                    201,
                    registrationResponse.statusCode()
            );

            String userId = registrationResponse.jsonPath()
                    .getString("data.id");

            checkCondition(
                    "Registered user ID returned",
                    userId != null && !userId.isBlank()
            );

            checkValue(
                    "Registration group verification",
                    "Do Not Use",
                    registrationResponse.jsonPath()
                            .getString("data.groupName")
            );

            checkValue(
                    "Initial approval status",
                    "pending",
                    registrationResponse.jsonPath()
                            .getString("data.approvalStatus")
            );

            // STEP 3: Approve the new user.
            test.info("STEP 3: Approve the newly registered user.");

            Response approvalResponse = given()
                    .header("Authorization", "Bearer " + adminToken)
                    .when()
                    .put("/admin/users/" + userId + "/approve")
                    .then()
                    .extract()
                    .response();

            logResponse("User Approval", approvalResponse);

            checkStatus(
                    "User approval",
                    200,
                    approvalResponse.statusCode()
            );

            checkValue(
                    "Updated approval status",
                    "approved",
                    approvalResponse.jsonPath()
                            .getString("data.approvalStatus")
            );

            // STEP 4: Promote the new user to Admin.
            test.info("STEP 4: Promote the approved user to Admin.");

            Response roleResponse = given()
                    .header("Authorization", "Bearer " + adminToken)
                    .header("Content-Type", "application/json")
                    .body(Map.of("role", "admin"))
                    .when()
                    .put("/admin/users/" + userId + "/role")
                    .then()
                    .extract()
                    .response();

            logResponse("Admin Role Promotion", roleResponse);

            checkStatus(
                    "Promotion to Admin",
                    200,
                    roleResponse.statusCode()
            );

            // STEP 5: Login using the newly registered user.
            test.info("STEP 5: Login using the new user's credentials.");

            Response newUserLoginResponse =
                    login(email, password);

            logResponse("New User Login", newUserLoginResponse);

            checkStatus(
                    "New user login",
                    200,
                    newUserLoginResponse.statusCode()
            );

            checkCondition(
                    "New user login success response",
                    newUserLoginResponse.jsonPath()
                            .getBoolean("success")
            );

            String newUserToken =
                    newUserLoginResponse.jsonPath()
                            .getString("data.token");

            String actualRole =
                    newUserLoginResponse.jsonPath()
                            .getString("data.user.role");

            checkCondition(
                    "New user authentication token returned",
                    newUserToken != null && !newUserToken.isBlank()
            );

            checkValue(
                    "New user's Admin role verification",
                    "admin",
                    actualRole
            );

            // STEP 6: Verify Admin dashboard access.
            test.info("STEP 6: Verify that the new Admin can access the dashboard.");

            Response dashboardResponse = given()
                    .header("Authorization", "Bearer " + newUserToken)
                    .when()
                    .get("/admin/dashboard")
                    .then()
                    .extract()
                    .response();

            logResponse("Admin Dashboard Access", dashboardResponse);

            checkStatus(
                    "Admin dashboard access",
                    200,
                    dashboardResponse.statusCode()
            );

            // Final report summary.
            test.log(
                    Status.PASS,
                    "API workflow completed successfully."
            );

            test.info("Final test user: " + firstName + " " + lastName);
            test.info("Generated email: " + email);
            test.info("Registration group: Do Not Use");
            test.info("Approval status: approved");
            test.info("Assigned role: admin");
            test.info("Admin dashboard access: successful");

            System.out.println("\n========== API TEST RESULTS ==========");
            System.out.println("Admin login: PASSED");
            System.out.println("Registration: PASSED");
            System.out.println("Group verification: PASSED");
            System.out.println("Approval: PASSED");
            System.out.println("Promotion to Admin: PASSED");
            System.out.println("New user login: PASSED");
            System.out.println("Admin role verification: PASSED");
            System.out.println("Admin dashboard access: PASSED");
            System.out.println("Generated email: " + email);
            System.out.println("======================================");

        } catch (AssertionError | RuntimeException e) {

            test.log(
                    Status.FAIL,
                    "API test failed: " + e.getMessage()
            );

            throw e;

        } finally {

            // Save the report even if the test fails.
            if (extent != null) {
                extent.flush();
            }
        }
    }

    private Response login(String email, String password) {

        return given()
                .header("Content-Type", "application/json")
                .body(Map.of(
                        "email", email,
                        "password", password
                ))
                .when()
                .post("/login")
                .then()
                .extract()
                .response();
    }

    private void logResponse(String stepName, Response response) {

        test.info("<b>" + stepName + "</b>");
        test.info("HTTP status code: " + response.statusCode());

        // Do not log authentication tokens or passwords.
        test.info("Response received from API.");
    }

    private void checkStatus(
            String step,
            int expected,
            int actual
    ) {

        if (expected == actual) {
            test.log(
                    Status.PASS,
                    step + " - Expected HTTP " + expected
                            + ", actual HTTP " + actual
            );
        } else {
            test.log(
                    Status.FAIL,
                    step + " - Expected HTTP " + expected
                            + ", actual HTTP " + actual
            );
        }

        assertEquals(
                expected,
                actual,
                step + " failed."
        );
    }

    private void checkValue(
            String step,
            String expected,
            String actual
    ) {

        if (expected.equals(actual)) {
            test.log(
                    Status.PASS,
                    step + " - Expected: " + expected
                            + ", Actual: " + actual
            );
        } else {
            test.log(
                    Status.FAIL,
                    step + " - Expected: " + expected
                            + ", Actual: " + actual
            );
        }

        assertEquals(expected, actual, step + " failed.");
    }

    private void checkCondition(
            String step,
            boolean condition
    ) {

        if (condition) {
            test.log(Status.PASS, step + " - Verified successfully.");
        } else {
            test.log(Status.FAIL, step + " - Verification failed.");
        }

        assertTrue(condition, step + " failed.");
    }

    private static String generatePassword() {

        StringBuilder password = new StringBuilder("Auto@");

        String upper = "ABCDEFGHJKLMNPQRSTUVWXYZ";
        String lower = "abcdefghijkmnopqrstuvwxyz";
        String digits = "23456789";
        String special = "!@#$%";

        password.append(randomCharacter(upper));
        password.append(randomCharacter(lower));
        password.append(randomCharacter(digits));
        password.append(randomCharacter(special));

        for (int i = 0; i < 12; i++) {
            password.append(randomCharacter(PASSWORD_CHARACTERS));
        }

        return password.toString();
    }

    private static char randomCharacter(String characters) {

        return characters.charAt(
                RANDOM.nextInt(characters.length())
        );
    }

    private static String requiredEnvironmentVariable(String name) {

        String value = System.getenv(name);

        assertNotNull(
                value,
                "Please set " + name + " in IntelliJ."
        );

        assertFalse(
                value.isBlank(),
                name + " must not be blank."
        );

        return value;
    }
}
