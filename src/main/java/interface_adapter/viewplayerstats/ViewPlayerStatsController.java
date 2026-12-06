package interface_adapter.viewplayerstats;

import java.util.Objects;
import usecase.viewplayerstats.ViewPlayerStatsInputBoundary;
import usecase.viewplayerstats.ViewPlayerStatsInputData;

/**
 * Forwards requests to view the current player's statistics.
 */
public class ViewPlayerStatsController {

    /** The input boundary of the statistics use case. */
    private final ViewPlayerStatsInputBoundary inputBoundary;

    /**
     * Creates the statistics controller.
     *
     * @param inputBoundary handles requests to view player statistics
     */
    public ViewPlayerStatsController(
            ViewPlayerStatsInputBoundary inputBoundary) {
        this.inputBoundary = Objects.requireNonNull(inputBoundary);
    }

    /**
     * Requests statistics for the currently logged-in player.
     */
    public void execute() {
        final ViewPlayerStatsInputData inputData =
                new ViewPlayerStatsInputData();

        inputBoundary.execute(inputData);
    }
}
