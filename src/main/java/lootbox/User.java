package lootbox;

/**
 * A registered account. The password is kept only as a PBKDF2 hash.
 */
public class User {

    private final int userId;
    private final String username;
    private final String passwordHash;
    private boolean loggedIn;

    public User(int userId, String username, String passwordHash) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }

    /**
     * Checks the password and marks this user as logged in when it matches.
     *
     * @return true if the password is correct
     */
    public boolean login(String passwordAttempt) {
        loggedIn = PasswordHasher.verify(passwordAttempt, passwordHash);
        return loggedIn;
    }

    public void logout() {
        loggedIn = false;
    }

    /** Used by AuthService when saving accounts. Never expose this outside the package. */
    String getPasswordHash() {
        return passwordHash;
    }
}
