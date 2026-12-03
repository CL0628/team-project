package use_case.leaderboard;

/**
 * Thrown when the leaderboard's rankings can't be loaded or saved.
 */
public class LeaderboardDataAccessException extends Exception {

    private static final long serialVersionUID = 1L;

    public LeaderboardDataAccessException(String message) {
        super(message);
    }

    public LeaderboardDataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
