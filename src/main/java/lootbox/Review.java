package lootbox;

import java.util.ArrayList;
import java.util.List;

// One review of a game, written by a user.
// Every review must include a disclosure that says how the reviewer got the game.
public class Review {

    // How the reviewer got the game. The reviewer must pick one.
    public enum Disclosure {
        PURCHASED("Purchased the game"),
        RECEIVED_FREE("Received the game for free"),
        PAID_TO_REVIEW("Paid to review the game");

        private final String label;

        Disclosure(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private final int reviewId;
    private final User author;
    private final Game game;
    private final String text;
    private final int score;
    private final Disclosure disclosure;
    private final List<Vote> votes = new ArrayList<>();

    public Review(int reviewId, User author, Game game, String text, int score, Disclosure disclosure) {
        // The disclosure is required: a review cannot be created without one.
        if (disclosure == null) {
            throw new IllegalArgumentException("A disclosure is required for every review.");
        }
        this.reviewId = reviewId;
        this.author = author;
        this.game = game;
        this.text = text;
        this.score = score;
        this.disclosure = disclosure;
    }

    // Adds this review to its game.
    public void publishReview() {
        game.addReview(this);
    }

    // The review as shown on the game page. The disclosure is always part of it.
    @Override
    public String toString() {
        return author.getUsername() + " - " + score + "/5   (votes: " + getVoteCount() + ")\n"
                + "   Disclosure: " + disclosure.getLabel() + "\n"
                + "   " + text;
    }

    // ---------- voting ----------

    // Returns false if the user is the author (you can't vote on your own review).
    public boolean upvote(User voter) {
        return castVote(voter, 1);
    }

    public boolean downvote(User voter) {
        return castVote(voter, -1);
    }

    private boolean castVote(User voter, int value) {
        if (voter == author) {
            return false;
        }
        // One vote per user: a new vote replaces the old one.
        votes.removeIf(v -> v.getVoter() == voter);
        votes.add(new Vote(voter, value));
        return true;
    }

    public int getVoteCount() {
        int total = 0;
        for (Vote v : votes) {
            total += v.getValue();
        }
        return total;
    }

    public int getVoteValue(User voter) {
        if (voter == null) {
            return 0;
        }
        for (Vote vote : votes) {
            if (vote.getVoter() == voter) {
                return vote.getValue();
            }
        }
        return 0;
    }

    public int getReviewId() { return reviewId; }
    public User getAuthor() { return author; }
    public Game getGame() { return game; }
    public String getText() { return text; }
    public int getScore() { return score; }
    public Disclosure getDisclosure() { return disclosure; }
}