package lootbox;

import java.util.ArrayList;
import java.util.List;

// A named list of games a user has saved, for example "Favorites".
public class UserList {

    private final String listName;
    private final List<Game> games = new ArrayList<>();

    public UserList(String listName) {
        this.listName = listName == null ? "" : listName.trim();
    }

    public String getListName() { return listName; }

    public int getGameCount() { return games.size(); }

    public List<Game> getGames() { return new ArrayList<>(games); }

    // Returns false if the game is already in the list.
    public boolean addGame(Game game) {
        if (games.contains(game)) {
            return false;
        }
        games.add(game);
        return true;
    }

    public boolean removeGame(Game game) {
        return games.remove(game);
    }

    public void clearGames() {
        games.clear();
    }
}
