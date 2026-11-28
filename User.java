package lootbox;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.*;

public class User {
    private final int userId;
    private final String username, email, salt, passwordHash;
    private final boolean admin;
    private boolean isLoggedIn;
    private final List<UserList> lists = new ArrayList<>();
    private int nextListId = 1;

    public User(int userId, String username, String email, String password, boolean admin) {
        this.userId = userId; this.username = username; this.email = email; this.admin = admin;
        byte[] s = new byte[16];
        new SecureRandom().nextBytes(s);
        this.salt = Base64.getEncoder().encodeToString(s);
        this.passwordHash = hash(password);
    }

    private String hash(String password) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest((salt + password).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(d);
        } catch (Exception e) { throw new IllegalStateException(e); }
    }

    public boolean login(String password) {
        isLoggedIn = passwordHash.equals(hash(password));
        return isLoggedIn;
    }

    public void logout() { isLoggedIn = false; }

    public UserList createList(String listName) {
        UserList l = new UserList(nextListId++, listName);
        lists.add(l);
        return l;
    }

    public List<UserList> getLists() { return lists; }
    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public boolean isAdmin() { return admin; }
    public boolean isLoggedIn() { return isLoggedIn; }
}