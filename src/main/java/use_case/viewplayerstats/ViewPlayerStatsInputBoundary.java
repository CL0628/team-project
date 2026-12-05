package use_case.viewplayerstats;


/**
 * Defines the entry point for viewing the current player's statistics.
 */
public interface ViewPlayerStatsInputBoundary {

    /**
     * Requests statistics for the currently logged-in player.
     *
     * @param inputData the request to view player statistics
     */
    void execute(ViewPlayerStatsInputData inputData);
}
