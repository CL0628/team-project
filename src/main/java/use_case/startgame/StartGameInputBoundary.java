package use_case.startgame;

/**
 * Input boundary for starting a new UNO game against bots.
 */
public interface StartGameInputBoundary {
    /**
     * Creates and initializes a new game for the logged-in player.
     *
     * @param inputData contains the logged-in player's ID
     */
    void execute(StartGameInputData inputData);
}
