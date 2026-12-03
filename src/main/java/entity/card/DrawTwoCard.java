package entity.card;

import entity.Game;

/**
 * Class representing draw two cards in UNO, which are colored.
 */
public class DrawTwoCard extends ColoredCard implements CardEffect {

    /**
     * Constructor of the DrawTwoCard.
     *
     * @param color the color of this card
     */
    public DrawTwoCard(CardColor color) {
        super(color);
    }

    /**
     * Apply the effect of the card in a game. DrawTwoCard forces the next player
     * to draw two cards from drawPile and skips the player.
     *
     * @param game The current Game that is running.
     */
    @Override
    public String applyEffect(Game game) {
        String nextPlayer = game.getNextPlayer().getId();
        game.drawCardsForNextPlayer(2);
        game.skipNextPlayer();
        return nextPlayer + " draws two cards";
    }

    /**
     * Getter for CardType.
     *
     * @return CardType.DRAW_TWO
     */
    @Override
    public CardType getCardType() {
        return CardType.DRAW_TWO;
    }

    /**
     * Returns a copy of this card.
     *
     * @return A copy of this.
     */
    @Override
    public Card copy() {
        DrawTwoCard copy = new DrawTwoCard(this.getColor());
        return copy;
    }
}
