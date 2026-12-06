package entity.card;

/**
 * An interface for cards that allows players to select a color.
 */
public interface ColorSelectable {

    /**
     * Sets the chosen color to a variable in ColorSelectable cards.
     *
     * @param chosenColor color chosen from player.
     */
    void getChosenColor(CardColor chosenColor);
}
