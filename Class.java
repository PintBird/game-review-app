import java.util.ArrayList;
import java.util.List;


class Vote {
    private int value; // +1 = upvote, -1 = downvote

    public Vote(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}

class Review {
    private int reviewId;
    private String content;
    private int score;
    private int voteCount;

    private Game game;                              // the Game that contains this review
    private User author;                            // the User who writes this review
    private final List<Vote> votes = new ArrayList<>(); // receives 0..*

    public Review(int reviewId, User author, Game game, String content, int score) {
        this.reviewId = reviewId;
        this.author = author;
        this.game = game;
        this.content = content;
        this.score = score;
        this.voteCount = 0;
    }

    public void publishReview() {
        game.addReview(this);
        game.updateOverallRating();
    }

    public void editReview(String newContent) {
        this.content = newContent;
    }

    public void upvote() {
        receiveVote(new Vote(1));
    }

    public void downvote() {
        receiveVote(new Vote(-1));
    }

    // Used by upvote/downvote and by User.castVote
    public void receiveVote(Vote vote) {
        votes.add(vote);
        voteCount += vote.getValue();
    }

    public int getReviewId() { return reviewId; }
    public String getContent() { return content; }
    public int getScore() { return score; }
    public int getVoteCount() { return voteCount; }
    public User getAuthor() { return author; }
    public List<Vote> getVotes() { return votes; }
}


class Game {
    private int gameId;
    private String title;
    private String description;
    private float overallRating;

    private final List<Review> reviews = new ArrayList<>(); // contains 0..*

    public Game(int gameId, String title, String description) {
        this.gameId = gameId;
        this.title = title;
        this.description = description;
        this.overallRating = 0f;
    }

    public Game displayDetails() {
        System.out.println("[" + gameId + "] " + title);
        System.out.println("  " + description);
        System.out.printf("  Rating: %.2f (%d reviews)%n", overallRating, reviews.size());
        return this;
    }

    public float updateOverallRating() {
        if (reviews.isEmpty()) {
            overallRating = 0f;
        } else {
            float sum = 0f;
            for (Review r : reviews) {
                sum += r.getScore();
            }
            overallRating = sum / reviews.size();
        }
        return overallRating;
    }

    public void addReview(Review review) {
        reviews.add(review);
    }

    public int getGameId() { return gameId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public float getOverallRating() { return overallRating; }
    public List<Review> getReviews() { return reviews; }
}


class GameCatalog {
    private final List<Game> games = new ArrayList<>(); // holds 0..*

    public void addToCatalog(Game game) {
        games.add(game);
    }

    public List<Game> searchGame(String query) {
        List<Game> results = new ArrayList<>();
        String q = query.toLowerCase();
        for (Game g : games) {
            if (g.getTitle().toLowerCase().contains(q)
                    || g.getDescription().toLowerCase().contains(q)) {
                results.add(g);
            }
        }
        return results;
    }
}

class UserList {
    private int listId;
    private String listName;
    private int gameCount;

    private final List<Game> games = new ArrayList<>(); // references 0..*

    public UserList(int listId, String listName) {
        this.listId = listId;
        this.listName = listName;
        this.gameCount = 0;
    }

    public void addGame(Game game) {
        games.add(game);
        gameCount = games.size();
    }

    public void removeGame(int gameId) {
        games.removeIf(g -> g.getGameId() == gameId);
        gameCount = games.size();
    }

    public List<Game> getGames() {
        return games;
    }

    public int getListId() { return listId; }
    public String getListName() { return listName; }
    public int getGameCount() { return gameCount; }
}


class User {
    private int userId;
    private String username;
    private String email;
    private boolean isLoggedIn;

    private final List<UserList> lists = new ArrayList<>();   // owns 0..*
    private final List<Review> reviews = new ArrayList<>();   // writes 0..*
    private final List<Vote> votes = new ArrayList<>();       // casts 0..*

    private int nextListId = 1;
    private int nextReviewId = 1;

    public User(int userId, String username, String email) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.isLoggedIn = false;
    }

    public boolean login() {
        isLoggedIn = true;
        return isLoggedIn;
    }

    public void logout() {
        isLoggedIn = false;
    }

    public UserList createList(String listName) {
        UserList list = new UserList(nextListId++, listName);
        lists.add(list);
        return list;
    }

    // Helpers for the "writes" and "casts" associations
    public Review writeReview(Game game, String content, int score) {
        Review review = new Review(nextReviewId++, this, game, content, score);
        review.publishReview();
        reviews.add(review);
        return review;
    }

    public void castVote(Review review, int value) {
        Vote vote = new Vote(value);
        votes.add(vote);
        review.receiveVote(vote);
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public boolean isLoggedIn() { return isLoggedIn; }
    public List<UserList> getLists() { return lists; }
    public List<Review> getReviews() { return reviews; }
    public List<Vote> getVotes() { return votes; }
}
