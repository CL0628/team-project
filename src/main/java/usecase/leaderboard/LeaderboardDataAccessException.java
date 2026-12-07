package usecase.leaderboard;

/**
 * Thrown when the leaderboard's rankings can't be loaded or saved.
 */
public class LeaderboardDataAccessException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception with a message describing what went wrong.
     *
     * @param message the reason the leaderboard couldn't be loaded or saved
     */
    public LeaderboardDataAccessException(String message) {
        super(message);
    }

    /**
     * Creates an exception with a message and the error that caused it.
     *
     * @param message the reason the leaderboard couldn't be loaded or saved
     * @param cause   the original error, such as a network or file error
     */
    public LeaderboardDataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}