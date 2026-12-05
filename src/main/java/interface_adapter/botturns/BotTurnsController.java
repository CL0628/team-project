package interface_adapter.botturns;

import use_case.botturns.BotTurnsInputBoundary;
import use_case.botturns.BotTurnsInputData;

/**
 * Requests a single bot turn.
 */
public class BotTurnsController {

    private final BotTurnsInputBoundary interactor;

    public BotTurnsController(BotTurnsInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String gameId,
                        String localPlayerId,
                        String expectedPlayerId) {
        interactor.execute(new BotTurnsInputData(
                gameId, localPlayerId, expectedPlayerId));
    }
}
