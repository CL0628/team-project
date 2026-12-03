package use_case.botturns;

import entity.Game;

/**
 * Handles bot turns until a human can act or the game ends.
 */
public interface BotTurnsInputBoundary {
    /**
     * Resolves consecutive bot turns in the given game.
     *
     * @param game the current game
     */
    void execute(Game game);
}
