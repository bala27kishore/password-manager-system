package model;

public class Credential {
    private int credentialId;
    private int userId;
    private String siteName;
    private String username;
    private String passwordEncrypted;
    private String notes;

    public Credential(int credentialId, int userId, String siteName, String username, String passwordEncrypted, String notes) {
        this.credentialId = credentialId;
        this.userId = userId;
        this.siteName = siteName;
        this.username = username;
        this.passwordEncrypted = passwordEncrypted;
        this.notes = notes;
    }

    public int getCredentialId() { return credentialId; }
    public int getUserId() { return userId; }
    public String getSiteName() { return siteName; }
    public String getUsername() { return username; }
    public String getPasswordEncrypted() { return passwordEncrypted; }
    public String getNotes() { return notes; }
}