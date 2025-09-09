package com.jts.hms;

import java.sql.*;
import java.util.Scanner;

public class HospitalLoginSystem 
{

    private Connection conn;

    public HospitalLoginSystem(Connection connection) 
    {
        this.conn = connection;
    }

    // Entry point for HospitalManagement.....start login
    public static String startLogin(Connection connection, Scanner scanner) throws SQLException 
    {
        HospitalLoginSystem loginSystem = new HospitalLoginSystem(connection);
        return loginSystem.start(scanner);
    }


    // Main login menu
    public String start(Scanner scanner) throws SQLException 
    {
        System.out.println("\n\n");
        System.out.println("===============================================================");
        System.out.println("        HOSPITAL MANAGEMENT SYSTEM LOGIN PORTAL");
        System.out.println("===============================================================");
        System.out.println("1. Admin Login");
        System.out.println("2. Doctor");
        System.out.println("3. Patient");
        
        int roleChoice = InputValidator.getInt(scanner, "Enter choice (1/2/3): ");

        //Choose a role for login
        switch (roleChoice) 
        {
            case 1: return loginAsAdmin(scanner);
            case 2: return doctorMenu(scanner);
            case 3: return patientMenu(scanner);
            default:
                System.out.println("Invalid choice.");
                return null;
        }
    }

    // ================= Admin ==================
    //Admin login with predefined credentials
    private String loginAsAdmin(Scanner scanner) 
    {
        System.out.print("Enter Admin Username: ");
        String username = scanner.nextLine();
        System.out.print("Enter Admin Password: ");
        String password = scanner.nextLine();

        // Hardcoded for now
        if (username.equals("admin") && password.equals("admin123")) 
        {
            System.out.println("Admin login successful.");
            return "admin";
        } else 
        {
            System.out.println("Invalid admin credentials.");
            return null;
        }
    }

    // ================= Doctor =================
    private String doctorMenu(Scanner scanner) throws SQLException 
    {
        System.out.println("\nDoctor Portal:");
        System.out.println("1. Login");
        System.out.println("2. Signup");
        System.out.print("Enter choice: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice == 1) 
        {
            return loginAsDoctor(scanner);
        } 
        else if (choice == 2) 
        {
            signupDoctor(scanner);
            return null; // needs admin approval
        } else 
        {
            System.out.println("Invalid choice.");
            return null;
        }
    }

    private String loginAsDoctor(Scanner scanner) throws SQLException 
    {
        System.out.print("Enter Doctor Username: ");
        String username = scanner.nextLine();
        System.out.print("Enter Doctor Password: ");
        String password = scanner.nextLine();

        String query = "SELECT status FROM doctors WHERE username=? AND password=?";
        try (PreparedStatement ps = conn.prepareStatement(query)) 
        {
            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) 
            {
                if (rs.next()) 
                {
                    String status = rs.getString("status");
                    if ("approved".equalsIgnoreCase(status)) 
                    {
                        System.out.println("Doctor login successful.");
                        return "doctor";
                    } 
                    else 
                    {
                        System.out.println("Doctor account is pending approval by admin.");
                        return null;
                    }
                }
            }
        }
        System.out.println("Invalid doctor credentials.");
        return null;
    }

    private void signupDoctor(Scanner scanner) throws SQLException 
    {
        String name = InputValidator.getString(scanner, "Enter Doctor Name: ");
        String specialization = InputValidator.getString(scanner, "Enter Department: ");
        String phone = InputValidator.getPhoneNumber(scanner, "Enter Phone Number: ");
        int consultation_fee = InputValidator.getInt(scanner, "Enter consultation fee: ");
        String username = InputValidator.getString(scanner, "Enter Username: ");
        String password = InputValidator.getString(scanner, "Enter Password: ");

        // Check if already exists
        String checkQuery = "SELECT id FROM doctors WHERE name=? AND phone_no=?";
        try (PreparedStatement checkPs = conn.prepareStatement(checkQuery)) 
        {
            checkPs.setString(1, name);
            checkPs.setString(2, phone);

            try (ResultSet rs = checkPs.executeQuery()) 
            {
                if (rs.next()) 
                {
                    System.out.println("A doctor with this name and phone number already exists!");
                    return;
                }
            }
        }

        String query = "INSERT INTO doctors (name, dept,phone_no,consultation_fee, username, password, status) " +
                       "VALUES (?, ?, ?, ?,?, ?, 'pending')";

        try (PreparedStatement ps = conn.prepareStatement(query)) 
        {
            ps.setString(1, name);
            ps.setString(2, specialization);
            ps.setString(3, phone);
            ps.setInt(4, consultation_fee);
            ps.setString(5, username);
            ps.setString(6, password);

            if (ps.executeUpdate() > 0) 
            {
                System.out.println("Doctor registered successfully. Awaiting admin approval.");
            } 
            else 
            {
                System.out.println("Doctor registration failed.");
            }
        }
    }

    // ================= Patient =================
    private String patientMenu(Scanner scanner) throws SQLException {
        System.out.println("\nPatient Portal:");
        System.out.println("1. Login");
        System.out.println("2. Signup");
        System.out.print("Enter choice: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice == 1) 
        {
            return loginAsPatient(scanner);
        } 
        else if (choice == 2) 
        {
            signupPatient(scanner);
            return null; // needs admin approval
        } 
        else 
        {
            System.out.println("Invalid choice.");
            return null;
        }
    }

    private String loginAsPatient(Scanner scanner) throws SQLException {
        System.out.print("Enter Patient Username: ");
        String username = scanner.nextLine();
        System.out.print("Enter Patient Password: ");
        String password = scanner.nextLine();

        String query = "SELECT status FROM patients WHERE username=? AND password=?";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) 
            {
                if (rs.next()) 
                {
                    String status = rs.getString("status");
                    if ("approved".equalsIgnoreCase(status)) 
                    {
                        System.out.println("Patient login successful.");
                        return "patient";
                    } 
                    else 
                    {
                        System.out.println("Patient account is pending approval by admin.");
                        return null;
                    }
                }
            }
        }
        System.out.println("Invalid patient credentials.");
        return null;
    }

    private void signupPatient(Scanner scanner) throws SQLException 
    {

        String name = InputValidator.getString(scanner, "Enter Patient Name: ");
        int age = InputValidator.getInt(scanner, "Enter Age: ");
        String gender = InputValidator.getGender(scanner, "Enter Gender: ");
        String username = InputValidator.getString(scanner, "Enter Username: ");
        String password = InputValidator.getString(scanner, "Enter Password: ");

    // Function to check if user is existing.....
    String checkQuery = "SELECT id FROM patients WHERE name=? AND age=? AND gender=?";
    try (PreparedStatement checkPs = conn.prepareStatement(checkQuery)) 
    {
        checkPs.setString(1, name);
        checkPs.setInt(2, age);
        checkPs.setString(3, gender);

        try (ResultSet rs = checkPs.executeQuery()) 
        {
            if (rs.next()) 
            {
                System.out.println("A patient with the same details already exists!");
                return;
            }
        }
    }

        String query = "INSERT INTO patients (name, age, gender, username, password, status) " +
                       "VALUES (?, ?, ?, ?,?, 'pending')";

        try (PreparedStatement ps = conn.prepareStatement(query)) 
        {
            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, gender);
            ps.setString(4, username);
            ps.setString(5, password);

            if (ps.executeUpdate() > 0) 
            {
                System.out.println("Patient registered successfully. Awaiting admin approval.");
            } 
            else 
            {
                System.out.println("Patient registration failed.");
            }
        }
    }

    // ================= Admin Approval ==================
    public void approveUsers(Scanner scanner) throws SQLException {
        while (true) {
            System.out.println("\n--- Approve/Reject Pending Users ---");
            System.out.println("1. View Pending Patients");
            System.out.println("2. View Pending Doctors");
            System.out.println("3. Back");
            System.out.print("Enter choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1: handleApproval(scanner, "patients"); break;
                case 2: handleApproval(scanner, "doctors"); break;
                case 3: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void handleApproval(Scanner scanner, String table) throws SQLException 
    {
        String idColumn = "id";

        String query = "SELECT " + idColumn + ", name, username FROM " + table + " WHERE status='pending'";
        try (PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) 
             {

            boolean hasPending = false;
            while (rs.next()) 
            {
                hasPending = true;
                int id = rs.getInt(idColumn);
                String name = rs.getString("name");
                String username = rs.getString("username");
                System.out.println(id + " | " + name + " | " + username);
            }

            if (!hasPending) 
            {
                System.out.println("No pending " + table + " found.");
                return;
            }

            System.out.print("Enter ID to approve/reject (0 to cancel): ");
            int id = scanner.nextInt();
            scanner.nextLine();
            if (id == 0) return;

            System.out.print("Approve or Reject? (a/r): ");
            String decision = scanner.nextLine().trim().toLowerCase();

            String update = "UPDATE " + table + " SET status=? WHERE " + idColumn + "=?";
            try (PreparedStatement updatePs = conn.prepareStatement(update)) 
            {
                if (decision.equals("a")) 
                {
                    updatePs.setString(1, "approved");
                } 
                else if (decision.equals("r")) 
                {
                    updatePs.setString(1, "rejected");
                } 
                else 
                {
                    System.out.println("Invalid input. Skipping...");
                    return;
                }
                updatePs.setInt(2, id);

                int rows = updatePs.executeUpdate();
                if (rows > 0) 
                {
                    System.out.println("User " + (decision.equals("a") ? "approved." : "rejected."));
                }
            }
        }
    }
}
