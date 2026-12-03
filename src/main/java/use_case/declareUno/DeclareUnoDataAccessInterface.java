package use_case.declareUno;

import entity.Game;

/**
 * Provides access to the active game for declaring UNO.
 */
public interface DeclareUnoDataAccessInterface {

    /**
     * Gets the current game.
     *
     * @return the current game, or null if no game is active
     */
    Game getCurrentGame();

    /**
     * Saves the updated game.
     *
     * @param game the game to save
     */
    void saveGame(Game game);
}
