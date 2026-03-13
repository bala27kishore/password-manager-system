package model;

public class User {
    private int userId;
    private String username;
    private String masterPasswordHash;
    private String salt;
    private String email;

    public User(int userId, String username, String masterPasswordHash, String salt, String email) {
        this.userId = userId;
        this.username = username;
        this.masterPasswordHash = masterPasswordHash;
        this.salt = salt;
        this.email = email;
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getMasterPasswordHash() { return masterPasswordHash; }
    public String getSalt() { return salt; }
    public String getEmail() { return email; }
}
