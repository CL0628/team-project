package entity;

import entity.card.CardColor;
import entity.card.DrawTwoCard;
import entity.card.NumberCard;
import entity.card.ReverseCard;
import entity.card.SkipCard;
import entity.card.WildCard;
import entity.card.WildDrawFourCard;

/**
 * Builds decks for UNO games.
 */
public class DeckFactory {


    /**
     * Creates a deck factory.
     */
    public DeckFactory() {
        // Factory instances are supplied to use cases by AppBuilder.
    }

    /**
     * Creates a standard 108-card UNO deck. Each color has one zero, two of each
     * number from one through nine, and two each of Skip, Reverse, and Draw Two.
     * The deck also includes four Wild cards and four Wild Draw Four cards.
     *
     * @return a new, unshuffled deck
     */
    public Deck createStandardDeck() {
        Deck deck = new Deck();

        for (CardColor color : CardColor.values()) {
            deck.addCard(new NumberCard(color, 0));

            for (int number = 1; number <= 9; number++) {
                deck.addCard(new NumberCard(color, number));
                deck.addCard(new NumberCard(color, number));
            }

            for (int i = 1; i <= 2; i++) {
                deck.addCard(new SkipCard(color));
                deck.addCard(new ReverseCard(color));
                deck.addCard(new DrawTwoCard(color));
            }
        }

        for (int i = 0; i < 4; i++) {
            deck.addCard(new WildCard());
            deck.addCard(new WildDrawFourCard());
        }

        return deck;
    }
}
