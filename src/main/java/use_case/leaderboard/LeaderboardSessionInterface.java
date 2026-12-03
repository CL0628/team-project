package use_case.leaderboard;

/**
 * Tells the leaderboard use case who is logged in.
 */
public interface LeaderboardSessionInterface {

    /**
     * Returns the logged-in player's username.
     *
     * @return the username, or null if nobody is logged in
     */
    String getCurrentPlayerId();
}
