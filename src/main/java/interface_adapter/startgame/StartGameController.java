package interface_adapter.startgame;

import usecase.startgame.StartGameInputBoundary;
import usecase.startgame.StartGameInputData;

/**
 * Turns the lobby's Start Game action into a start-game use-case request.
 */
public class StartGameController {

    private final StartGameInputBoundary startGameInteractor;

    /**
     * Constructor of the controller.
     *
     * @param startGameInteractor a Start Game Interactor.
     */
    public StartGameController(StartGameInputBoundary startGameInteractor) {
        this.startGameInteractor = startGameInteractor;
    }

    /**
     * Starts a game with the selected initial hand size.
     *
     * @param playerId the human player's ID
     * @param cardsDealt the initial number of cards per player
     */
    public void execute(String playerId, int cardsDealt) {
        StartGameInputData inputData =
                new StartGameInputData(playerId, cardsDealt);

        startGameInteractor.execute(inputData);
    }
}