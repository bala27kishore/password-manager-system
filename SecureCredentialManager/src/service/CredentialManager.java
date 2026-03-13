package service;

import db.DatabaseConnection;
import java.sql.*;

public class CredentialManager {

    public static boolean addCredential(int userId, String siteName, String username, String password, String notes) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String encryptedPassword = EncryptionService.encrypt(password);
            PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO credentials (user_id, site_name, username, password_encrypted, notes) VALUES (?, ?, ?, ?, ?)");
            stmt.setInt(1, userId);
            stmt.setString(2, siteName);
            stmt.setString(3, username);
            stmt.setString(4, encryptedPassword);
            stmt.setString(5, notes);
            return stmt.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void viewCredentials(int userId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM credentials WHERE user_id=?");
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                System.out.println("Site: " + rs.getString("site_name"));
                System.out.println("Username: " + rs.getString("username"));
                System.out.println("Password: " + EncryptionService.decrypt(rs.getString("password_encrypted")));
                System.out.println("Notes: " + rs.getString("notes"));
                System.out.println("---------------------------");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean deleteCredential(int credentialId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement("DELETE FROM credentials WHERE credential_id=?");
            stmt.setInt(1, credentialId);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}