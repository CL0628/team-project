package entity.card;

import entity.Game;

/**
 * Represents a skip card in UNO. Skip cards are colored.
 */
public class SkipCard extends ColoredCard implements CardEffect {

    /**
     * Constructor of a SkipCard.
     *
     * @param color the color of this card
     */
    public SkipCard(CardColor color) {
        super(color);
    }

    /**
     * Playing this card skips the next player.
     *
     * @param game The current Game that is running.
     * @return An effect message
     */
    @Override
    public String applyEffect(Game game) {
        String player = game.getNextPlayer().getId();
        game.skipNextPlayer();
        return "Skipped " + player;
    }

    /**
     * Getter for CardType.
     *
     * @return CardType
     */
    @Override
    public CardType getCardType() {
        return CardType.SKIP;
    }

    /**
     * Returns a copy of this card.
     *
     * @return A copy of this.
     */
    @Override
    public Card copy() {
        SkipCard copy = new SkipCard(this.getColor());
        return copy;
    }
}
