package use_case.playcard;

import entity.card.Card;
import entity.card.CardColor;
import use_case.ingame.InGameSnapshot;

import java.util.List;

/**
 * Output Data for the PlayCard Use Case.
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

    public Card getPlayedCard() {
        return playedCard;
    }

    public List<Card> getUpdatedHand() {
        return updatedHand;
    }

    public String getNextPlayerId() {
        return nextPlayerId;
    }

    public CardColor getCurrentColor() {
        return currentColor;
    }

    public boolean isGameFinished() {
        return gameFinished;
    }

    public String getEffectMessage() {
        return effectMessage;
    }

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
