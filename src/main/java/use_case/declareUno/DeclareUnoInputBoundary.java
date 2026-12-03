package use_case.declareUno;

/**
 * The input boundary for declaring UNO.
 */
public interface DeclareUnoInputBoundary {

    /**
     * Executes the Declare UNO use case.
     *
     * @param inputData the player requesting to declare UNO
     */
    void execute(DeclareUnoInputData inputData);

    /**
     * Handles an expired UNO declaration timer.
     *
     * @param inputData identifies the game, window and player
     */
    void handleTimeout(UnoTimeoutInputData inputData);
}
