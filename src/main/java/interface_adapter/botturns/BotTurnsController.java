package interface_adapter.botturns;

import use_case.botturns.BotTurnsInputBoundary;
import use_case.botturns.BotTurnsInputData;

/**
 * Requests a single bot turn.
 */
public class BotTurnsController {

    private final BotTurnsInputBoundary interactor;

    /**
     * Creates the bot turns controller.
     *
     * @param interactor the use case that handles bot turns
     */
    public BotTurnsController(BotTurnsInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Requests a single bot turn.
     *
     * @param gameId the current game's identifier
     * @param localPlayerId the local player's identifier
     * @param expectedPlayerId the bot expected to take this turn
     */
    public void execute(String gameId,
                        String localPlayerId,
                        String expectedPlayerId) {
        interactor.execute(new BotTurnsInputData(
                gameId, localPlayerId, expectedPlayerId));
    }
}
