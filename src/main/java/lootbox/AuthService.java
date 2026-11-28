package lootbox;

import java.io.*;
import java.util.ArrayList;

// Handles FR1: creating accounts and logging in.
public class AuthService {

    private static final String FILE_NAME = "users.txt";

    private ArrayList<User> users = new ArrayList<>();
    private User currentUser = null;

    public AuthService() {
        loadUsers();
    }

    // Returns null if it worked, or an error message if it didn't.
    public String register(String username, String email, String password, boolean admin) {
        if (username.length() < 3 || username.length() > 20) {
            return "Username must be 3-20 characters.";
        }
        if (!username.matches("[A-Za-z0-9_]+")) {
            return "Username can only use letters, numbers, and underscores.";
        }
        if (password.length() < 8) {
            return "Password must be at least 8 characters.";
        }
        if (findUser(username) != null) {
            return "That username is already taken.";
        }

        int newId = users.size() + 1;
        users.add(new User(newId, username, email, password, admin));
        saveUsers();
        return null;
    }

    // Returns the User if the login worked, or null if not.
    public User login(String username, String password) {
        User user = findUser(username);
        if (user == null) {
            return null;
        }
        if (user.login(password)) {
            currentUser = user;
            return user;
        }
        return null;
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

    // Looks up a stored user by name (ignoring upper/lower case), or null.
    public User getUser(String username) {
        return findUser(username);
    }

    // Looks for a user by name. Ignores upper/lower case so "Bob" and "bob" are the same.
    private User findUser(String username) {
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    // ---------- saving and loading ----------
    // Each line in users.txt looks like:  id,username,email,admin,password

    private void saveUsers() {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (User u : users) {
                out.println(u.getUserId() + "," + u.getUsername() + "," + u.getEmail()
                        + "," + u.isAdmin() + "," + u.getPassword());
            }
        } catch (IOException e) {
            System.out.println("Could not save users: " + e.getMessage());
        }
    }

    private void loadUsers() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return;   // first time running, no users yet
        }
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = in.readLine()) != null) {
                // limit of 5 so a password with a comma in it still works
                String[] parts = line.split(",", 5);
                if (parts.length == 5) {
                    int id = Integer.parseInt(parts[0]);
                    boolean admin = Boolean.parseBoolean(parts[3]);
                    users.add(new User(id, parts[1], parts[2], parts[4], admin));
                } else if (parts.length == 3) {
                    // older file format: id,username,password
                    int id = Integer.parseInt(parts[0]);
                    users.add(new User(id, parts[1], parts[2]));
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load users: " + e.getMessage());
        }
    }
}
