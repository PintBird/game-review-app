package lootbox;

public class User {
    private int userId;
    private String username;
    private String email;
    private boolean isLoggedIn;
    private String password;   // saved as plain text

    public User(int userId, String username, String password) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.email = "";
        this.isLoggedIn = false;
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public boolean isLoggedIn() { return isLoggedIn; }
    public String getPassword() { return password; }

    // from the class diagram: login() and logout()
    public boolean login(String attempt) {
        isLoggedIn = password.equals(attempt);
        return isLoggedIn;
    }

    public void logout() {
        isLoggedIn = false;
    }
}