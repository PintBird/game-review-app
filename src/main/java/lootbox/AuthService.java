package lootbox;

import java.io.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

// Handles FR1: creating accounts and logging in.
public class AuthService {

    private static final String FILE_NAME = "users.txt";
    private static final String SAVED_GAMES_FILE_NAME = "saved-games.txt";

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

    public void loadSavedGames(User user, GameCatalog catalog) throws IOException {
        Set<Integer> gameIds = readSavedGameIds().get(user.getUserId());
        UserList savedGames = user.getOrCreateList("Saved Games");
        savedGames.clearGames();
        if (gameIds == null) {
            return;
        }
        for (int gameId : gameIds) {
            Game game = catalog.findById(gameId);
            if (game != null) {
                savedGames.addGame(game);
            }
        }
    }

    public void saveSavedGames(User user) throws IOException {
        Map<Integer, Set<Integer>> savedByUser = readSavedGameIds();
        Set<Integer> gameIds = new LinkedHashSet<>();
        for (UserList list : user.getLists()) {
            if (list.getListName().equalsIgnoreCase("Saved Games")) {
                for (Game game : list.getGames()) {
                    gameIds.add(game.getGameId());
                }
            }
        }
        savedByUser.put(user.getUserId(), gameIds);
        try (BufferedWriter out = new BufferedWriter(new FileWriter(SAVED_GAMES_FILE_NAME))) {
            for (Map.Entry<Integer, Set<Integer>> entry : savedByUser.entrySet()) {
                for (int gameId : entry.getValue()) {
                    out.write(entry.getKey() + "," + gameId);
                    out.newLine();
                }
            }
        }
    }

    private Map<Integer, Set<Integer>> readSavedGameIds() throws IOException {
        Map<Integer, Set<Integer>> savedByUser = new LinkedHashMap<>();
        File file = new File(SAVED_GAMES_FILE_NAME);
        if (!file.exists()) {
            return savedByUser;
        }
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = in.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length != 2) {
                    throw new IOException("Invalid saved-game entry on line " + lineNumber + ".");
                }
                try {
                    int userId = Integer.parseInt(parts[0]);
                    int gameId = Integer.parseInt(parts[1]);
                    savedByUser.computeIfAbsent(userId, key -> new LinkedHashSet<>()).add(gameId);
                } catch (NumberFormatException exception) {
                    throw new IOException("Invalid saved-game entry on line " + lineNumber + ".", exception);
                }
            }
        }
        return savedByUser;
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
