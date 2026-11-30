package use_case.leaderboard;

/**
 * Entry point into the View Leaderboard use case.
 */
public interface LeaderboardInputBoundary {

    /**
     * Loads the leaderboard.
     *
     * @param inputData how many top players to show
     */
    void execute(LeaderboardInputData inputData);
}
