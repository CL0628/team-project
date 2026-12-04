package entity.card;

import entity.Game;

/**
 * Represents a wild draw four card in UNO, which is a type of wild card.
 */
public class WildDrawFourCard extends WildCard implements CardEffect, ColorSelectable {

    /**
     * Applying a WildDrawFourCard changes the currentColor of the game to the choice of
     * the currentPlayer and forces the nextPlayer to draw four cards from the draw pile.
     *
     * @param game The current Game that is running.
     */
    @Override
    public String applyEffect(Game game) {
        String changeColorMsg = super.applyEffect(game);
        String nextPlayer = game.getNextPlayer().getId();

        game.drawCardsForNextPlayer(4);
        game.skipNextPlayer();
        String drawCardMsg =  nextPlayer + " draws four cards";

        return changeColorMsg + "." + drawCardMsg;
    }

    /**
     * Getter for CardType.
     *
     * @return CardType.WILD_DRAW_FOUR
     */
    @Override
    public CardType getCardType() {
        return CardType.WILD_DRAW_FOUR;
    }

    /**
     * Returns a copy of this card.
     *
     * @return A copy of this.
     */
    @Override
    public Card copy() {
        WildDrawFourCard copy = new WildDrawFourCard();
        return copy;
    }

}
