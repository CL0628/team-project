package usecase.playcard;

import entity.card.Card;
import entity.card.CardColor;
import java.util.List;
import usecase.ingame.InGameSnapshot;

/**
 * Carries the result of a successful card play and the updated table state to the presenter.
 */
public class PlayCardOutputData {

    private final Card playedCard;
    private final List<Card> updatedHand;
    private final String nextPlayerId;
    private final CardColor currentColor;
    private final String effectMessage;
    private final boolean gameFinished;
    private final String winnerId;
    private final InGameSnapshot inGameSnapshot;

    /**
     * Creates the output for a successful card play.
     *
     * @param playedCard the card moved to the discard pile
     * @param updatedHand the cards remaining in the player’s hand after the play
     * @param nextPlayerId the active player’s ID after the play, or the winning player’s ID
     *                     if the game ended
     * @param currentColor the active color after the card’s effect is applied
     * @param effectMessage a description of the card’s effect, or {@code null}
     *                      if there is no message
     * @param gameFinished whether the game ended with this play
     * @param winnerId the winner’s ID, or {@code null} if the game is still in progress
     * @param inGameSnapshot the updated table state for the presenter
     */
    public PlayCardOutputData(Card playedCard, List<Card> updatedHand, String nextPlayerId,
                              CardColor currentColor, String effectMessage,
                              boolean gameFinished, String winnerId,
                              InGameSnapshot inGameSnapshot) {
        this.playedCard = playedCard;
        this.updatedHand = updatedHand;
        this.nextPlayerId = nextPlayerId;
        this.currentColor = currentColor;
        this.effectMessage = effectMessage;
        this.gameFinished = gameFinished;
        this.winnerId = winnerId;
        this.inGameSnapshot = inGameSnapshot;
    }

    /**
     * Gets the played card.
     *
     * @return the card moved to the discard pile
     */
    public Card getPlayedCard() {
        return playedCard;
    }

    /**
     * Gets the player's updated hand.
     *
     * @return the cards remaining in the hand of the player who played the card
     */
    public List<Card> getUpdatedHand() {
        return updatedHand;
    }

    /**
     * Gets the player ID recorded after the play.
     *
     * @return the active player’s ID after the play, or the winning player’s ID if the game ended
     */
    public String getNextPlayerId() {
        return nextPlayerId;
    }

    /**
     * Gets the active color.
     *
     * @return the color used to match cards after the play
     */
    public CardColor getCurrentColor() {
        return currentColor;
    }

    /**
     * Indicates whether the game has finished.
     *
     * @return {@code true} if this play ended the game
     */
    public boolean isGameFinished() {
        return gameFinished;
    }

    /**
     * Gets the card's effect message.
     *
     * @return a description of the card’s effect, or {@code null} if there is no message
     */
    public String getEffectMessage() {
        return effectMessage;
    }

    /**
     * Gets the winner's ID.
     *
     * @return the winner’s ID, or {@code null} if the game is still in progress
     */
    public String getWinnerId() {
        return winnerId;
    }

    /**
     * Returns the complete table state after this play, ready for the presenter.
     *
     * @return an immutable table snapshot
     */
    public InGameSnapshot getInGameSnapshot() {
        return inGameSnapshot;
    }
}
