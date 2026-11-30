package use_case.drawcard;

import entity.card.Card;
import use_case.ingame.InGameSnapshot;

/**
 * Output data for the Draw Card use case.
 */
public class DrawCardOutputData {

    private final Card drawnCard;
    private final InGameSnapshot inGameSnapshot;

    /**
     * Creates the result of drawing one card.
     *
     * @param drawnCard the card drawn by the player
     * @param inGameSnapshot the table state after drawing and advancing the turn
     */
    public DrawCardOutputData(Card drawnCard, InGameSnapshot inGameSnapshot) {
        this.drawnCard = drawnCard;
        this.inGameSnapshot = inGameSnapshot;
    }

    /**
     * Returns the drawn card.
     *
     * @return the card drawn by the player
     */
    public Card getDrawnCard() {
        return drawnCard;
    }

    /**
     * Returns the updated table state.
     *
     * @return the table snapshot after the draw
     */
    public InGameSnapshot getInGameSnapshot() {
        return inGameSnapshot;
    }
}
