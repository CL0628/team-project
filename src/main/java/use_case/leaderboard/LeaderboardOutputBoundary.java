package use_case.leaderboard;

/**
 * How the View Leaderboard use case reports its result.
 */
public interface LeaderboardOutputBoundary {

    /**
     * Shows that the leaderboard is loading.
     */
    void prepareLoadingView();

    /**
     * Shows the loaded leaderboard.
     *
     * @param outputData the ranked players
     */
    void prepareSuccessView(LeaderboardOutputData outputData);

    /**
     * Shows an error when the leaderboard can't be loaded.
     *
     * @param errorMessage the message to show
     */
    void prepareFailView(String errorMessage);
}
