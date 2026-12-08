package dataaccess;

import entity.Game;
import usecase.botturns.BotTurnsDataAccessInterface;
import usecase.completegame.CompleteGameDataAccessInterface;
import usecase.declareuno.DeclareUnoDataAccessInterface;
import usecase.drawcard.DrawCardDataAccessInterface;
import usecase.playcard.PlayCardDataAccessInterface;
import usecase.startgame.StartGameDataAccessInterface;

/**
 * DAO of game object. Storage data for the current, running game only. Not persistent.
 */
public class InMemoryGameDataAccessObject
        implements PlayCardDataAccessInterface, StartGameDataAccessInterface,
        DrawCardDataAccessInterface, CompleteGameDataAccessInterface,
        DeclareUnoDataAccessInterface, BotTurnsDataAccessInterface {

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
