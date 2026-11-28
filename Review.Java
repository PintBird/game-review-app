import java.util.ArrayList;

public class Review {
    private int reviewId;
    private User author;
    private String content;
    private int score;
    private int voteCount = 0;
    private ArrayList<Vote> votes = new ArrayList<>();

    public Review(int reviewId, User author, String content, int score) {
        this.reviewId = reviewId;
        this.author = author;
        this.content = content;
        this.score = score;
    }

}