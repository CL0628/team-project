package interface_adapter.leaderboard;

import use_case.leaderboard.LeaderboardInputBoundary;
import use_case.leaderboard.LeaderboardInputData;

import java.util.Objects;

/**
 * Starts the View Leaderboard use case.
 */
public final class LeaderboardController {

    /** 3 players on the podium plus 6 rows in the list. */
    public static final int TOP_COUNT = 9;

    private final LeaderboardInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor the use case to run
     */
    public LeaderboardController(LeaderboardInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    /**
     * Loads (or reloads) the leaderboard.
     */
    public void execute() {
        interactor.execute(new LeaderboardInputData(TOP_COUNT));
    }
}
