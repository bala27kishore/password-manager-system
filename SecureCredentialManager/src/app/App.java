package app;

import service.AuthenticationManager;
import service.CredentialManager;
import service.PasswordGenerator;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== Secure Credential Management Backend ===");
        System.out.println("1. Register User");
        System.out.println("2. Login User");
        int choice = sc.nextInt();
        sc.nextLine();

        if (choice == 1) {
            System.out.print("Enter Username: ");
            String uname = sc.nextLine();
            System.out.print("Enter Password: ");
            String pwd = sc.nextLine();
            System.out.print("Enter Email: ");
            String email = sc.nextLine();

            if (AuthenticationManager.registerUser(uname, pwd, email))
                System.out.println("✅ User registered successfully!");
            else
                System.out.println("❌ Registration failed!");
        } else if (choice == 2) {
            System.out.print("Enter Username: ");
            String uname = sc.nextLine();
            System.out.print("Enter Password: ");
            String pwd = sc.nextLine();

            int userId = AuthenticationManager.loginUser(uname, pwd);
            if (userId != -1) {
                System.out.println("✅ Login successful! User ID: " + userId);
                System.out.println("1. Add Credential  2. View Credentials");
                int op = sc.nextInt();
                sc.nextLine();

                if (op == 1) {
                    System.out.print("Enter Site: ");
                    String site = sc.nextLine();
                    System.out.print("Enter Username: ");
                    String u = sc.nextLine();
                    System.out.print("Enter Password (or press Enter to auto-generate): ");
                    String p = sc.nextLine();
                    if (p.isEmpty()) p = PasswordGenerator.generatePassword(12);
                    System.out.print("Enter Notes: ");
                    String notes = sc.nextLine();

                    if (CredentialManager.addCredential(userId, site, u, p, notes))
                        System.out.println("✅ Credential added!");
                    else
                        System.out.println("❌ Failed to add credential.");
                } else if (op == 2) {
                    CredentialManager.viewCredentials(userId);
                } else {
                    System.out.println("❌ Invalid option!");
                }
            } else {
                System.out.println("❌ Invalid login credentials!");
            }
        } else {
            System.out.println("❌ Invalid choice!");
        }

        sc.close();
    }
}
