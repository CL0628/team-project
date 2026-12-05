package use_case.viewplayerstats;

/**
 * Receives success or failure results from the statistics use case.
 */
public interface ViewPlayerStatsOutputBoundary {
    /**
     * Presents the statistics returned by the use case.
     *
     * @param outputData the player's statistics snapshot
     */
    void presentSuccess(ViewPlayerStatsOutputData outputData);

    /**
     * Presents the reason a statistics request failed.
     *
     * @param message describes why statistics could not be displayed
     */
    void presentFailure(String message);
}
