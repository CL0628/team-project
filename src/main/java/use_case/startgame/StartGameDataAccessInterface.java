package use_case.startgame;

import entity.Game;

/** Stores the game created by the start-game use case. */
public interface StartGameDataAccessInterface {

    /**
     * Stores the newly created game as the active game.
     *
     * @param game the initialized game to save
     */
    void saveGame(Game game);
}
