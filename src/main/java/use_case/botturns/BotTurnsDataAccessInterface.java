package use_case.botturns;

import entity.Game;

/**
 * Provides access to the active game for bot turns.
 */
public interface BotTurnsDataAccessInterface {
    Game getCurrentGame();

    void saveGame(Game game);
}
