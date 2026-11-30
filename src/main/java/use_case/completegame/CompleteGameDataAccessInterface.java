package use_case.completegame;

import entity.Game;

/**
 * Provides access to the current game for completion.
 */
public interface CompleteGameDataAccessInterface {

    Game getCurrentGame();
}