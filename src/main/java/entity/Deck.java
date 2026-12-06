package entity;

import entity.card.Card;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A class representing the deck in a UNO game. Always
 * It manages card avaliability and random selection
 * The end of cardPile represents the top of the deck
 */
public class Deck {

    // Represents the Deck, where the end of this list represents the top of the deck
    // and the front of the list represents the bottom of the deck
    private List<Card> cardPile;

    /**
     * Constructor of deck. Creates an empty deck.
     */
    public Deck() {
        cardPile = new ArrayList<>();
    }

    /**
     * Shuffles the cards in the cardPile.
     */
    public void shuffle() {
        Collections.shuffle(cardPile);
    }

    /**
     * Draws one card from the Deck.
     *
     * @return the card from the top of the deck.
     */
    public Card drawCard() {
        return cardPile.remove(cardPile.size() - 1);
    }

    /**
     * Extracts a specified number of cards from the top of the Deck.
     *
     * @param n number of cards to draw from the Deck
     * @return returns n cards from the Deck
     */
    public List<Card> drawCards(int n) {
        List<Card> drawnCards = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            drawnCards.add(cardPile.remove(cardPile.size() - 1));
        }
        return drawnCards;
    }

    /**
     * Adds a single card back to the top of the Deck.
     *
     * @param card card to return back into the Deck
     */
    public void addCard(Card card) {
        cardPile.add(card);
    }

    /**
     * Returns the number of cards remaining in the deck.
     *
     * @return the current draw-pile size
     */
    public int size() {
        return cardPile.size();
    }

    /**
     * Deal cards from cardPile to players one by one. Called at the start of a game.
     *
     * @param numCards number of cards dealt for each player
     * @param players players to deal cards to
     */
    public void dealCards(int numCards, List<Player> players) {
        for (Player player : players) {
            List<Card> cardsDrawn = this.drawCards(numCards);
            player.takeCards(cardsDrawn);
        }
    }

}
