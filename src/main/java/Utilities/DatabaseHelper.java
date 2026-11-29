
package Utilities;

import java.io.File;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseHelper {

    private static final String DB_URL =
            "jdbc:h2:file:./target/users_db";

    private static final String CSV_PATH =
            "target/registered_users.csv";

    // Create database table
    static {
        try {
            new File("target").mkdirs();

            try (Connection conn =
                         DriverManager.getConnection(DB_URL, "sa", "");
                 Statement stmt = conn.createStatement()) {

                String sql =
                        "CREATE TABLE IF NOT EXISTS registered_users (" +
                                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                                "first_name VARCHAR(255), " +
                                "last_name VARCHAR(255), " +
                                "email VARCHAR(255), " +
                                "password VARCHAR(255), " +
                                "user_group VARCHAR(255), " +
                                "role VARCHAR(50), " +
                                "run_date VARCHAR(50), " +
                                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

                stmt.execute(sql);
            }

            File csv = new File(CSV_PATH);

            if (!csv.exists() || csv.length() == 0) {
                try (FileWriter writer = new FileWriter(csv, true)) {
                    writer.write(
                            "FirstName,LastName,Email,Password,Group,Role,RunDate,CreatedAt\n"
                    );
                }
            }

        } catch (Exception e) {
            throw new RuntimeException(
                    "Database initialization failed", e
            );
        }
    }

    // Save user to database and CSV
    public static void saveUser(
            String firstName,
            String lastName,
            String email,
            String password,
            String group,
            String role,
            String runDate
    ) {

        String sql =
                "INSERT INTO registered_users " +
                        "(first_name, last_name, email, password, user_group, role, run_date) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn =
                     DriverManager.getConnection(DB_URL, "sa", "");
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, email);
            ps.setString(4, password);
            ps.setString(5, group);
            ps.setString(6, role);
            ps.setString(7, runDate);

            ps.executeUpdate();

            System.out.println("USER SAVED: " + email);

        } catch (Exception e) {
            throw new RuntimeException("Failed to save user to database", e);
        }

        // Save user to CSV
        try (FileWriter writer = new FileWriter(CSV_PATH, true)) {

            writer.write(
                    firstName + "," +
                            lastName + "," +
                            email + "," +
                            password + "," +
                            group + "," +
                            role + "," +
                            runDate + "," +
                            java.time.LocalDateTime.now() + "\n"
            );

        } catch (Exception e) {
            throw new RuntimeException("Failed to save user to CSV", e);
        }
    }

    // Display all registered users
    public static void printAllUsers() {

        String sql =
                "SELECT * FROM registered_users ORDER BY created_at DESC";

        try (Connection conn =
                     DriverManager.getConnection(DB_URL, "sa", "");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("========== REGISTERED USERS ==========");

            while (rs.next()) {

                System.out.println(
                        rs.getString("email") + " | " +
                                rs.getString("user_group") + " | " +
                                rs.getString("role") + " | " +
                                rs.getString("run_date")
                );
            }

            System.out.println("======================================");

        } catch (Exception e) {
            throw new RuntimeException("Failed to retrieve users", e);
        }
    }
}
