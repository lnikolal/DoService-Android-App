package rs.nikola.doservice.model;

public class LoginResponse {
    private String username;
    private String message;
    private String role;

    // Getteri i setteri
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
