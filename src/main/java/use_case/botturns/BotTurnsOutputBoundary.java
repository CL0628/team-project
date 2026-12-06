package use_case.botturns;

import use_case.ingame.InGameSnapshot;

/**
 * Presents the results of bot turns.
 */
public interface BotTurnsOutputBoundary {
    /**
     * Presents the result of a successful bot turn.
     *
     * @param snapshot the updated game state
     * @param message the message describing the bot's action
     */
    void prepareSuccessView(InGameSnapshot snapshot,
                                String message);

    /**
     * Presents a bot turn error.
     *
     * @param message the error message to display
     */
    void prepareFailView(String message);

}
