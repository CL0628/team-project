package use_case.completegame;

import entity.Game;

/**
 * Provides access to the current game for completion.
 */
public interface CompleteGameDataAccessInterface {

    /**
     * Returns the game currently stored by the application.
     *
     * @return the current game, or null if no game is available
     */
    Game getCurrentGame();
}