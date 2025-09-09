package com.jts.hms;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class HospitalManagement {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try (Connection conn = DatabaseService.getConnection()) 
		{
            Patient patient = new Patient(conn);
            Doctor doctor = new Doctor(conn);
            BookAppointment appointment = new BookAppointment(conn, patient, doctor);
			Bill bill = new Bill(conn);

            String role = HospitalLoginSystem.startLogin(conn,sc);

            if (role == null) {
                System.out.println("Login failed.");
                return;
            }

            while (true) {
                switch (role) {
                    case "patient":
                        System.out.println("\n=== Patient Portal ===");
                        System.out.println("1. View Doctors");
                        System.out.println("2. Book Appointment");
                        System.out.println("3.View Prescription");
						System.out.println("4. View Bill");
                        System.out.println("5. Exit");
                        System.out.print("Enter your choice: ");
                        int patientChoice = sc.nextInt();

                        switch (patientChoice) {
                            case 1: doctor.viewDoctors(); break;
                            case 2: appointment.bookAppointment(); break;
                            case 3: doctor.viewPrescriptionByPatientId(); break;
							case 4: bill.viewBills(); break;
                            case 5: return;
                            default: System.out.println("Invalid choice.");
                        }
                        break;

                    case "admin":
                        System.out.println("\n=== Admin Portal ===");
                        System.out.println("1. View Patients");
                        System.out.println("2. View Doctors");
                        System.out.println("3. Analyse Reports");
                        System.out.println("4. Approve/Reject Users");
                        System.out.println("5. Exit");
                        System.out.print("Enter your choice: ");
                        int adminChoice = sc.nextInt();

                        switch (adminChoice) {
                            case 1: patient.viewPatients(); break;
                            case 2: doctor.viewDoctors(); break;
                            case 3:
                                AdminReports reports = new AdminReports(conn);
                                reports.showReportsMenu();
                                break;
                            case 4:
                                HospitalLoginSystem loginSystem = new HospitalLoginSystem(conn);
                                loginSystem.approveUsers(sc);
                                break;
                            case 5: return;
                            default: System.out.println("Invalid choice.");
                        }
                        break;

                    case "doctor":
                        System.out.println("\n=== Doctor Portal ===");
                        System.out.println("1. View Patients");
                        System.out.println("2. Add Prescription");
						System.out.println("3. View Prescription");
						System.out.println("4. Add Bill");
                        System.out.println("5. Exit");
                        System.out.print("Enter your choice: ");
                        int doctorChoice = sc.nextInt();

                        switch (doctorChoice) 
						{
                            case 1: patient.viewPatients(); break;
							case 2: doctor.addPrescriptionToPatient(); break;
							case 3: doctor.viewPrescriptionByPatientId(); break;
							case 4: bill.addBill(); break;
                            case 5: return;
                            default: System.out.println("Invalid choice.");
                        }
                        break;

                    default:
                        System.out.println("Unknown role. Exiting.");
                        return;
                }
            }
        } catch (ClassNotFoundException e) {
            System.out.println("JDBC Driver not found. " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } finally {
            sc.close();
        }
    }
}
