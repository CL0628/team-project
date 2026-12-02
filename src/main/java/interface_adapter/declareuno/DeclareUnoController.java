package interface_adapter.declareuno;

import use_case.declareUno.DeclareUnoInputBoundary;
import use_case.declareUno.DeclareUnoInputData;
import use_case.declareUno.UnoTimeoutInputData;

/**
 * Handles requests to declare UNO from the view.
 */
public class DeclareUnoController {

    private final DeclareUnoInputBoundary interactor;

    /**
     * Creates the Declare UNO controller.
     *
     * @param interactor the Declare UNO use case
     */
    public DeclareUnoController(DeclareUnoInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Requests a UNO declaration for the given player.
     *
     * @param playerId the ID of the player declaring UNO
     */
    public void execute(String playerId) {
            final DeclareUnoInputData inputData =
                    new DeclareUnoInputData(playerId);
            interactor.execute(inputData);
    }

    /**
     * Passes an expired UNO timer to the use case.
     *
     * @param gameId the game associated with the timer
     * @param windowId the declaration window associated with the timer
     * @param playerId the player who needed to declare UNO
     */
    public void handleTimeout(
            String gameId, String windowId, String playerId) {
        final UnoTimeoutInputData inputData =
                new UnoTimeoutInputData(gameId, windowId, playerId);
        interactor.handleTimeout(inputData);
    }
}
