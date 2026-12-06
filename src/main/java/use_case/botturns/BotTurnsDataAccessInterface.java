package use_case.botturns;

import entity.Game;

/**
 * Provides access to the active game for bot turns.
 */
public interface BotTurnsDataAccessInterface {

    /**
     * Returns the current game.
     *
     * @return the current game
     */
    Game getCurrentGame();

    /**
     * Saves the current game.
     *
     * @param game the game to save
     */
    void saveGame(Game game);
}
