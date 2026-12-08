package entity;

import entity.card.Card;
import java.util.ArrayList;
import java.util.List;

/**
 * Factory for creating common player objects.
 */
public class PlayerFactory {

    /**
     * Init a player with a specified hand.
     *
     * @param id Player id
     * @param hand Player hand
     * @return Player with specified id and hand
     */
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
            botPlayers.add(new BotPlayer("Bot " + (i + 1), List.of()));
        }
        return botPlayers;
    }
}
