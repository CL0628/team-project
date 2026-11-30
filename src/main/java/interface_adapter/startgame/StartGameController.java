package interface_adapter.startgame;

import use_case.startgame.StartGameInputBoundary;
import use_case.startgame.StartGameInputData;

/**
 * Turns the lobby's Start Game action into a start-game use-case request.
 */
public class StartGameController {

    private final StartGameInputBoundary startGameInteractor;

    public StartGameController(StartGameInputBoundary startGameInteractor) {
        this.startGameInteractor = startGameInteractor;
    }

    /**
     * Starts a game for the logged-in player.
     *
     * @param playerId the ID of the logged-in player
     */
    public void execute(String playerId) {
        startGameInteractor.execute(new StartGameInputData(playerId));
    }
}