package lootbox;

import java.util.ArrayList;
import java.util.List;

public class User {
    private int userId;
    private String username;
    private String email;
    private boolean isLoggedIn;
    private boolean admin;
    private String password;   // saved as plain text
    private final List<UserList> lists = new ArrayList<>();

    public User(int userId, String username, String password) {
        this(userId, username, "", password, false);
    }

    public User(int userId, String username, String email, String password, boolean admin) {
        this.userId = userId;
        this.username = username;
        this.email = email == null ? "" : email;
        this.password = password;
        this.admin = admin;
        this.isLoggedIn = false;
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public boolean isLoggedIn() { return isLoggedIn; }
    public String getPassword() { return password; }
    public boolean isAdmin() { return admin; }

    public void setEmail(String email) { this.email = email == null ? "" : email; }

    // The user's saved-game lists. Callers get the live list so changes stick.
    public List<UserList> getLists() { return lists; }

    public UserList createList(String name) {
        UserList list = new UserList(name);
        lists.add(list);
        return list;
    }

    public UserList getOrCreateList(String name) {
        for (UserList list : lists) {
            if (list.getListName().equalsIgnoreCase(name)) {
                return list;
            }
        }
        return createList(name);
    }

    // from the class diagram: login() and logout()
    public boolean login(String attempt) {
        isLoggedIn = password.equals(attempt);
        return isLoggedIn;
    }

    public void logout() {
        isLoggedIn = false;
    }
}
