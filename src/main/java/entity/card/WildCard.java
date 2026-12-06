package entity.card;

import entity.Game;
import entity.Player;

/**
 * Represents the wild card in UNO.
 */
public class WildCard extends Card implements CardEffect, ColorSelectable {

    private CardColor chosenColor;

    /**
     * Sets the color chosen by the player.
     */
    public void getChosenColor(CardColor color) {
        chosenColor = color;
    }

    /**
     * Applying a WildCard changes the currentColor of the game to the choice of the player.
     *
     * @param game The current Game that is running.
     */
    @Override
    public String applyEffect(Game game) {
        game.changeColor(chosenColor);
        String player = game.getCurrentPlayer().getId();
        return player + " changed the color to " + chosenColor;
    }

    /**
     * Return CardType.
     *
     * @return CardType of this card
     */
    @Override
    public CardType getCardType() {
        return CardType.WILD;
    }

    /**
     * Returns a copy of this card.
     *
     * @return A copy of this.
     */
    @Override
    public Card copy() {
        WildCard copy = new WildCard();
        return copy;
    }

}
