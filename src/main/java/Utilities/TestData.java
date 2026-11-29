
package Utilities;

import java.security.SecureRandom;
import java.util.UUID;

public class TestData {

    private static final SecureRandom random = new SecureRandom();

    // Real first names
    private static final String[] FIRST_NAMES = {
            "Thando", "Sipho", "Lerato", "Ayanda",
            "Nosipho", "Lindokuhle", "Siyanda",
            "Zanele", "Nandi", "Sibusiso",
            "Mpho", "Khanyisile", "Bongani",
            "Nomsa", "Lungelo", "Amahle",
            "Daniel", "Michael", "Sarah",
            "Jessica", "David", "Emily"
    };

    // Real surnames
    private static final String[] LAST_NAMES = {
            "Dlamini", "Nkosi", "Mthembu", "Khumalo",
            "Zulu", "Mokoena", "Ndlovu",
            "Mahlangu", "Cele", "Mkhize",
            "Naidoo", "Pillay", "Smith",
            "Jones", "Williams", "Brown",
            "Molefe", "Sithole", "Gumede",
            "Shabalala", "Ngcobo"
    };

    public static String randomFirstName() {
        return FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
    }

    public static String randomLastName() {
        return LAST_NAMES[random.nextInt(LAST_NAMES.length)];
    }

    public static String randomEmail(String firstName) {
        return firstName.toLowerCase()
                + UUID.randomUUID().toString().substring(0, 8)
                + "@gmail.com";
    }

    public static String randomPassword() {
        return "Test@" + UUID.randomUUID()
                .toString().substring(0, 8);
    }

    public static final String BASE_URL =
            "https://ndosisimplifiedautomation.vercel.app";

    public static final String ADMIN_EMAIL =
            "Task1Automtion@gmail.com";

    public static final String ADMIN_PASSWORD =
            "1234@9704";

    public static final String GROUP =
            "Do Not Use (2026)";
}
