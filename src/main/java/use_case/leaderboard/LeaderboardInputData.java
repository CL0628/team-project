package use_case.leaderboard;

/**
 * The request for the View Leaderboard use case.
 */
public final class LeaderboardInputData {

    private final int count;

    /**
     * Creates the request.
     *
     * @param count how many top players to show
     */
    public LeaderboardInputData(int count) {
        this.count = count;
    }

    public int getCount() {
        return count;
    }
}
