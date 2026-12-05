package use_case.completegame;

/**
 * Defines the entry point for completing the current game.
 */
public interface CompleteGameInputBoundary {

    /**
     * Validates and records the current game's result.
     */
    void execute();
}