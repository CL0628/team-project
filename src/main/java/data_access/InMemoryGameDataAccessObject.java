package data_access;

import entity.Game;
import use_case.playcard.PlayCardDataAccessInterface;
import use_case.startgame.StartGameDataAccessInterface;

public class InMemoryGameDataAccessObject
        implements PlayCardDataAccessInterface, StartGameDataAccessInterface {

    private Game currentGame;

    @Override
    public Game getCurrentGame() {
        return currentGame;
    }

    @Override
    public void saveGame(Game game) {
        this.currentGame = game;
    }
}
