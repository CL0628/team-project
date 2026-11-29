package entity;

import entity.card.Card;

import java.util.ArrayList;
import java.util.List;

/**
 * Factory for creating common player objects
 */
public class PlayerFactory {

    public Player createPlayer(String id, List<Card> hand) {
        return new Player(id, hand);
    }

    /**
     * Init bots with empty hands.
     *
     * @param botNumber number of bots to be created
     * @return list of botPlayers of specified count
     */
    public List<BotPlayer> createBots(int botNumber) {
        List<BotPlayer> botPlayers = new ArrayList<BotPlayer>();
        for (int i = 0; i < botNumber; i++) {
            botPlayers.add(new BotPlayer("Bot " + botNumber, List.of()));
        }
        return botPlayers;
    }
}
