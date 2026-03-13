package service;

import db.DatabaseConnection;  
import java.security.MessageDigest;
import java.sql.*;
import java.util.Base64;
import java.util.Random;

public class AuthenticationManager {

    public static boolean registerUser(String username, String password, String email) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String salt = generateSalt();
            String hashedPassword = hashPassword(password, salt);

            PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO users (username, master_password_hash, salt, email) VALUES (?, ?, ?, ?)");
            stmt.setString(1, username);
            stmt.setString(2, hashedPassword);
            stmt.setString(3, salt);
            stmt.setString(4, email);
            return stmt.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static int loginUser(String username, String password) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE username=?");
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String salt = rs.getString("salt");
                String storedHash = rs.getString("master_password_hash");
                String inputHash = hashPassword(password, salt);

                if (storedHash.equals(inputHash)) {
                    return rs.getInt("user_id");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    private static String generateSalt() {
        byte[] salt = new byte[16];
        new Random().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    private static String hashPassword(String password, String salt) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(Base64.getDecoder().decode(salt));
        return Base64.getEncoder().encodeToString(md.digest(password.getBytes()));
    }
}