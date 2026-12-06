package entity;

import entity.card.Card;
import entity.card.CardColor;
import java.util.List;

/**
 * Factory for creating game entities.
 */
public class GameFactory {


    /**
     * Creates a game with the supplied players, draw pile, and starting discard.
     * Play starts with the first player and proceeds clockwise.
     *
     * @param settings the game configuration
     * @param players the two to four players in clockwise order, with their initial hands dealt
     * @param drawPile the deck remaining after dealing and removing the starting discard
     * @param firstDiscard the initial top card of the discard pile
     * @param initialColor the active color at the start of play
     * @return the newly initialized game
     * @throws IllegalArgumentException if the player count is outside the range of two to four
     * @throws NullPointerException if an argument or a player is null
     */
    public Game create(GameSetting settings, List<Player> players, Deck drawPile,
                       Card firstDiscard, CardColor initialColor) {
        return new Game(settings, players, drawPile, firstDiscard, initialColor);
    }
}
