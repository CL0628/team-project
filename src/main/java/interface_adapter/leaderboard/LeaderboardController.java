package interface_adapter.leaderboard;

import use_case.leaderboard.LeaderboardInputBoundary;
import use_case.leaderboard.LeaderboardInputData;

import java.util.Objects;
import java.util.concurrent.Executor;

/**
 * Starts the View Leaderboard use case. It runs on the given executor, so loading
 * from the internet doesn't freeze the window.
 */
public final class LeaderboardController {

    /** 3 players on the podium plus 6 rows in the list. */
    public static final int TOP_COUNT = 9;

    private final LeaderboardInputBoundary interactor;
    private final Executor executor;

    /**
     * Creates the controller.
     *
     * @param interactor the use case to run
     * @param executor   where to run it (a background thread in the app, or Runnable::run in tests)
     */
    public LeaderboardController(LeaderboardInputBoundary interactor, Executor executor) {
        this.interactor = Objects.requireNonNull(interactor);
        this.executor = Objects.requireNonNull(executor);
    }

    /**
     * Loads (or reloads) the leaderboard.
     */
    public void execute() {
        executor.execute(() -> interactor.execute(new LeaderboardInputData(TOP_COUNT)));
    }
}
