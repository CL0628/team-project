package data_access;

import entity.Game;
import use_case.completegame.CompleteGameDataAccessInterface;
import use_case.playcard.PlayCardDataAccessInterface;
import use_case.startgame.StartGameDataAccessInterface;
import use_case.drawcard.DrawCardDataAccessInterface;
import use_case.declareUno.DeclareUnoDataAccessInterface;

public class InMemoryGameDataAccessObject
        implements PlayCardDataAccessInterface, StartGameDataAccessInterface, DrawCardDataAccessInterface,
        CompleteGameDataAccessInterface, DeclareUnoDataAccessInterface {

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
