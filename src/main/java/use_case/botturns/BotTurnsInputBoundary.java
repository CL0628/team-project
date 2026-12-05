package use_case.botturns;

/**
 * Handles bot turns until a human can act or the game ends.
 */
public interface BotTurnsInputBoundary {

    void execute(BotTurnsInputData inputData);
}
