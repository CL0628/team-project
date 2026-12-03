package use_case.drawcard;

import entity.Game;

/**
 * Provides access to the active game for the Draw Card use case.
 */
public interface DrawCardDataAccessInterface {

    /**
     * Returns the active game.
     *
     * @return the active game, or null if no game is active
     */
    Game getCurrentGame();

    /**
     * Saves the updated game.
     *
     * @param game the game to save
     */
    void saveGame(Game game);
}
