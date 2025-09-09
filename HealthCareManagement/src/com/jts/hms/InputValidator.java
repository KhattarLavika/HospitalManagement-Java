package com.jts.hms;

import java.util.Scanner;

public class InputValidator {

    // Read a valid integer with prompt
    public static int getInt(Scanner scanner, String prompt) {
        int value;
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                value = Integer.parseInt(input);
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }

    // Read a non-empty string
    public static String getString(Scanner scanner, String prompt) {
        String value;
        while (true) {
            System.out.print(prompt);
            value = scanner.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("Input cannot be empty.");
        }
    }

    // Read a valid phone number (10 digits)
    public static String getPhoneNumber(Scanner scanner, String prompt) {
        String phone;
        while (true) {
            System.out.print(prompt);
            phone = scanner.nextLine().trim();
            if (phone.matches("\\d{10}")) return phone;
            System.out.println("Invalid phone number. Must be 10 digits.");
        }
    }

    // Read gender: male, female, or other
    public static String getGender(Scanner scanner, String prompt) {
        String gender;
        while (true) {
            System.out.print(prompt);
            gender = scanner.nextLine().trim().toLowerCase();
            if (gender.equals("male") || gender.equals("female") || gender.equals("other")) return gender;
            System.out.println("Invalid gender. Enter male, female, or other.");
        }
    }
}
