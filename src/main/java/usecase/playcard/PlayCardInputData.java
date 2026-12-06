package usecase.playcard;

import entity.card.CardColor;

/**
 * The Input Data for the Play Card Use Case.
 */
public class PlayCardInputData {

    private final String playerid;
    private final int selectedCardIndex;
    private final CardColor chosenColor; // only for wild cards

    /**
     * Constructor of the Input Data.
     *
     * @param playerid id of player who's playing a card
     * @param selectedCardIndex index of card to be played from the player's hand
     * @param chosenColor player's selected color when they play a ColorSelectable card
     */
    public PlayCardInputData(String playerid, int selectedCardIndex, CardColor chosenColor) {
        this.playerid = playerid;
        this.selectedCardIndex = selectedCardIndex;
        this.chosenColor = chosenColor;
    }

    /**
     * Getter method of player id.
     *
     * @return player id
     */
    public String getPlayerid() {
        return playerid;
    }

    /**
     * Getter method of selected card index.
     *
     * @return selected card index
     */
    public int getSelectedCardIndex() {
        return selectedCardIndex;
    }

    /**
     * Getter method of chosen color.
     *
     * @return chosen color
     */
    public CardColor getChosenColor() {
        return chosenColor;
    }
}
