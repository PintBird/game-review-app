package lootbox;

/** One user's upvote (+1) or downvote (-1) on a review. */
public class Vote {
    private final User voter;
    private final int value;

    public Vote(User voter, int value) { this.voter = voter; this.value = value; }
    public User getVoter() { return voter; }
    public int getValue() { return value; }
}