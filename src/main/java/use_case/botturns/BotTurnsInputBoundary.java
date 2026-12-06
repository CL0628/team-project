package use_case.botturns;

/**
 * Handles bot turns.
 */
public interface BotTurnsInputBoundary {

    /**
     * Executes one bot turn.
     *
     * @param inputData the game and player identifiers for the bot turn
     */
    void execute(BotTurnsInputData inputData);
}
