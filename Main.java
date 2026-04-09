import java.sql.*;
import java.util.Scanner;

/**
 * Main.java
 * Blood Bank Management System – menu-driven console application.
 *
 * Features:
 *   1. Register Donor
 *   2. Search Available Blood
 *   3. Mark Unit as Used
 *   4. View Stock Summary
 *   5. Exit
 */
public class Main {

    private static final Scanner sc = new Scanner(System.in);

    // ─────────────────────────────────────────────────────────────────────────
    // ENTRY POINT
    // ─────────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        System.out.println("============================================");
        System.out.println("    Welcome to The Blood Bank System");
        System.out.println("       IEM | UEM Kolkata  –  April 2026");
        System.out.println("============================================\n");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");
            System.out.println();

            switch (choice) {
                case 1 -> registerDonor();
                case 2 -> searchAvailableBlood();
                case 3 -> markUnitAsUsed();
                case 4 -> viewStockSummary();
                case 5 -> {
                    running = false;
                    DBConnection.closeConnection();
                    System.out.println("Thank you for using The Blood Bank System. Goodbye!");
                }
                default -> System.out.println("[!] Invalid choice. Please enter 1-5.\n");
            }
        }
        sc.close();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // MENU
    // ─────────────────────────────────────────────────────────────────────────
    private static void printMenu() {
        System.out.println("====== Blood Bank System ======");
        System.out.println("1. Register Donor");
        System.out.println("2. Search Available Blood");
        System.out.println("3. Mark Unit as Used");
        System.out.println("4. View Stock Summary");
        System.out.println("5. Exit");
        System.out.println("================================");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // FEATURE 1 – Register Donor
    // ─────────────────────────────────────────────────────────────────────────
    private static void registerDonor() {
        System.out.println("--- Register New Donor ---");

        System.out.print("Enter donor name       : ");
        String name = sc.nextLine().trim();

        int age = readInt("Enter donor age        : ");

        System.out.print("Enter blood group (e.g. A+, O-, B+, AB+): ");
        String bloodGroup = sc.nextLine().trim().toUpperCase();

        // Validate blood group
        if (!isValidBloodGroup(bloodGroup)) {
            System.out.println("[!] Invalid blood group. Accepted values: A+, A-, B+, B-, AB+, AB-, O+, O-\n");
            return;
        }

        String sql = "INSERT INTO donors (name, age, blood_group) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, bloodGroup);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    System.out.println("[✔] Donor registered successfully! Donor ID: " + keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("[✘] Error registering donor: " + e.getMessage());
        }
        System.out.println();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // FEATURE 2 – Search Available Blood
    // ─────────────────────────────────────────────────────────────────────────
    private static void searchAvailableBlood() {
        System.out.println("--- Search Available Blood ---");
        System.out.print("Enter blood group (e.g. O+): ");
        String bloodGroup = sc.nextLine().trim().toUpperCase();

        String sql = "SELECT donor_id, name, age, donated_on "
                   + "FROM donors "
                   + "WHERE blood_group = ? AND status = 'available' "
                   + "ORDER BY donated_on";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, bloodGroup);
            ResultSet rs = ps.executeQuery();

            int count = 0;
            System.out.printf("%-10s %-20s %-5s %-12s%n", "Donor ID", "Name", "Age", "Donated On");
            System.out.println("--------------------------------------------------");

            while (rs.next()) {
                count++;
                System.out.printf("%-10d %-20s %-5d %-12s%n",
                        rs.getInt("donor_id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getDate("donated_on").toString());
            }

            if (count == 0) {
                System.out.println("No available units found for blood group: " + bloodGroup);
            } else {
                System.out.println("--------------------------------------------------");
                System.out.println("Total available units for " + bloodGroup + ": " + count);
            }
        } catch (SQLException e) {
            System.err.println("[✘] Error searching blood: " + e.getMessage());
        }
        System.out.println();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // FEATURE 3 – Mark Unit as Used
    // ─────────────────────────────────────────────────────────────────────────
    private static void markUnitAsUsed() {
        System.out.println("--- Mark Blood Unit as Used ---");
        int donorId = readInt("Enter Donor ID to mark as used: ");

        // First check current status
        String checkSql = "SELECT status, blood_group, name FROM donors WHERE donor_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

            checkPs.setInt(1, donorId);
            ResultSet rs = checkPs.executeQuery();

            if (!rs.next()) {
                System.out.println("[!] Donor ID " + donorId + " not found.\n");
                return;
            }

            String currentStatus = rs.getString("status");
            String name          = rs.getString("name");
            String bloodGroup    = rs.getString("blood_group");

            if ("used".equalsIgnoreCase(currentStatus)) {
                System.out.println("[!] Donor ID " + donorId + " (" + name + ", " + bloodGroup
                        + ") is already marked as 'used'.\n");
                return;
            }

            // Proceed to update
            String updateSql = "UPDATE donors SET status = 'used' WHERE donor_id = ?";
            try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                updatePs.setInt(1, donorId);
                int rows = updatePs.executeUpdate();
                if (rows > 0) {
                    System.out.println("[✔] Donor ID " + donorId + " (" + name + ", " + bloodGroup
                            + ") marked as 'used' successfully.");
                }
            }

        } catch (SQLException e) {
            System.err.println("[✘] Error updating status: " + e.getMessage());
        }
        System.out.println();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // FEATURE 4 – View Stock Summary
    // ─────────────────────────────────────────────────────────────────────────
    private static void viewStockSummary() {
        System.out.println("--- Blood Stock Summary ---");
        String sql = "SELECT blood_group, COUNT(*) AS available_units "
                   + "FROM donors "
                   + "WHERE status = 'available' "
                   + "GROUP BY blood_group "
                   + "ORDER BY blood_group";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.printf("%-12s %-15s%n", "Blood Group", "Available Units");
            System.out.println("---------------------------");

            int total = 0;
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                int units = rs.getInt("available_units");
                total += units;
                System.out.printf("%-12s %-15d%n",
                        rs.getString("blood_group"), units);
            }

            if (!hasData) {
                System.out.println("No available blood units in stock.");
            } else {
                System.out.println("---------------------------");
                System.out.printf("%-12s %-15d%n", "TOTAL", total);
            }

        } catch (SQLException e) {
            System.err.println("[✘] Error fetching stock summary: " + e.getMessage());
        }
        System.out.println();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────────────────────

    /** Reads an integer from stdin, re-prompting on bad input. */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("[!] Please enter a valid number.");
            }
        }
    }

    /** Validates standard ABO blood group strings. */
    private static boolean isValidBloodGroup(String bg) {
        return bg.matches("^(A|B|AB|O)[+-]$");
    }
}
