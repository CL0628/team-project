package usecase.playcard;

import entity.Game;

/**
 * DAO interface for the Play Card Use Case.
 */
public interface PlayCardDataAccessInterface {

    /**
     * Returns the current game at play.
     *
     * @return the current game at play
     */
    Game getCurrentGame();

    /**
     * Updates the state of the current game as players play cards.
     *
     * @param game the current game at play
     */
    void saveGame(Game game);
}