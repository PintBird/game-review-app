package lootbox;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * FR1: account creation and login.
 *
 * <p>Accounts are stored one per line in a text file:
 * {@code id,username,passwordHash}. Passwords are never written in plain text.
 * The default file is {@code users.txt} in the working directory; tests (and
 * later the desktop app) can pass a different path.</p>
 */
public class AuthService {

    public static final int MIN_USERNAME_LENGTH = 3;
    public static final int MAX_USERNAME_LENGTH = 20;
    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MAX_PASSWORD_LENGTH = 128;

    private static final String DEFAULT_USER_FILE = "users.txt";

    private final Path userFile;
    private final List<User> users = new ArrayList<>();
    private User currentUser;

    public AuthService() {
        this(Paths.get(DEFAULT_USER_FILE));
    }

    public AuthService(Path userFile) {
        this.userFile = userFile.toAbsolutePath();
        loadUsers();
    }

    /**
     * Creates an account with a unique username.
     *
     * @return {@code null} when the account was created, otherwise a message
     *         explaining why it was rejected
     */
    public String register(String username, String password) {
        if (username == null || password == null) {
            return "Username and password are required.";
        }

        String name = username.trim();
        String validationError = validate(name, password);
        if (validationError != null) {
            return validationError;
        }
        if (findUser(name) != null) {
            return "That username is already taken.";
        }

        User user = new User(nextUserId(), name, PasswordHasher.hash(password));
        users.add(user);
        try {
            saveUsers();
        } catch (IOException e) {
            users.remove(user);
            return "Could not save the account. Please try again.";
        }
        return null;
    }

    /**
     * Logs in with an existing username and password.
     *
     * @return the user when the credentials are correct, otherwise {@code null}
     */
    public User login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        User user = findUser(username.trim());
        if (user == null || !user.login(password)) {
            return null;
        }
        currentUser = user;
        return user;
    }

    public void logout() {
        if (currentUser != null) {
            currentUser.logout();
            currentUser = null;
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public Path getUserFile() {
        return userFile;
    }

    private String validate(String username, String password) {
        if (username.length() < MIN_USERNAME_LENGTH || username.length() > MAX_USERNAME_LENGTH) {
            return "Username must be " + MIN_USERNAME_LENGTH + "-" + MAX_USERNAME_LENGTH + " characters.";
        }
        if (!username.matches("[A-Za-z0-9_]+")) {
            return "Username can only use letters, numbers, and underscores.";
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            return "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.";
        }
        if (password.length() > MAX_PASSWORD_LENGTH) {
            return "Password must be " + MAX_PASSWORD_LENGTH + " characters or fewer.";
        }
        return null;
    }

    /** Usernames are unique regardless of upper/lower case. */
    private User findUser(String username) {
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }
        return null;
    }

    private int nextUserId() {
        return users.stream().mapToInt(User::getUserId).max().orElse(0) + 1;
    }

    private void saveUsers() throws IOException {
        Path parent = userFile.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path temp = Files.createTempFile(parent, "users-", ".tmp");
        try {
            try (BufferedWriter out = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                for (User user : users) {
                    out.write(user.getUserId() + "," + user.getUsername() + "," + user.getPasswordHash());
                    out.newLine();
                }
            }
            Files.move(temp, userFile, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private void loadUsers() {
        if (!Files.exists(userFile)) {
            return;
        }

        boolean upgradedPlaintext = false;
        try (BufferedReader in = Files.newBufferedReader(userFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(",", 3);
                if (parts.length != 3) {
                    continue;
                }
                try {
                    int id = Integer.parseInt(parts[0].trim());
                    String username = parts[1].trim();
                    String stored = parts[2].trim();
                    if (username.isEmpty() || stored.isEmpty() || findUser(username) != null) {
                        continue;
                    }
                    if (!stored.startsWith(PasswordHasher.PREFIX + "$")) {
                        // Older versions saved plain text. Hash it in place so the
                        // account keeps working and the file is upgraded on save.
                        stored = PasswordHasher.hash(stored);
                        upgradedPlaintext = true;
                    }
                    users.add(new User(id, username, stored));
                } catch (NumberFormatException ignored) {
                    // Skip malformed lines instead of refusing to start.
                }
            }
        } catch (IOException e) {
            System.err.println("Could not load accounts from " + userFile + ": " + e.getMessage());
            return;
        }

        if (upgradedPlaintext) {
            try {
                saveUsers();
            } catch (IOException e) {
                System.err.println("Could not upgrade " + userFile + ": " + e.getMessage());
            }
        }
    }
}
