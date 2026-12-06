package use_case.ingame;

import entity.Direction;
import entity.card.Card;
import entity.card.CardColor;
import java.util.List;
import java.util.Objects;

/**
 * Complete, immutable table data produced by a gameplay use case.
 *
 * <p>This type deliberately stays outside the Swing interface adapter so presenters can
 * publish a complete screen update without reading a data access object.</p>
 */
public final class InGameSnapshot {
    private final String localPlayerId;
    private final String activePlayerId;
    private final String gameId;
    private final String unoWindowId;
    private final List<Card> localPlayerHand;
    private final List<PlayerSnapshot> opponents;
    private final Card topDiscardCard;
    private final int drawPileCount;
    private final Direction currentDirection;
    private final boolean declareUnoVisible;
    private final boolean gameFinished;
    private final String winnerId;
    private final CardColor currentColor;

    /**
     * Creates a snapshot of the current game.
     *
     * @param localPlayerId the local player's identifier
     * @param activePlayerId the active player's identifier
     * @param localPlayerHand the cards in the local player's hand
     * @param opponents the opponents' information
     * @param topDiscardCard the top card in the discard pile
     * @param drawPileCount the number of cards in the draw pile
     * @param currentDirection the current direction of play
     * @param declareUnoVisible whether the UNO declaration button is visible
     * @param gameFinished whether the game has finished
     * @param winnerId the winner's identifier
     * @param gameId the current game's identifier
     * @param unoWindowId the UNO declaration window's identifier
     * @param currentColor the current active colour
     * @throws NullPointerException if a required argument is null
     * @throws IllegalArgumentException if the draw pile count is negative
     */
    public InGameSnapshot(String localPlayerId, String activePlayerId,
                          List<Card> localPlayerHand, List<PlayerSnapshot> opponents,
                          Card topDiscardCard, int drawPileCount,
                          Direction currentDirection, boolean declareUnoVisible,
                          boolean gameFinished, String winnerId, String gameId,
                          String unoWindowId, CardColor currentColor) {
        this.localPlayerId = Objects.requireNonNull(localPlayerId,
                "localPlayerId must not be null");
        this.activePlayerId = Objects.requireNonNull(activePlayerId,
                "activePlayerId must not be null");
        this.localPlayerHand = List.copyOf(Objects.requireNonNull(localPlayerHand,
                "localPlayerHand must not be null"));
        this.opponents = List.copyOf(Objects.requireNonNull(opponents,
                "opponents must not be null"));
        this.topDiscardCard = topDiscardCard;
        if (drawPileCount < 0) {
            throw new IllegalArgumentException("drawPileCount must not be negative");
        }
        this.drawPileCount = drawPileCount;
        this.currentDirection = Objects.requireNonNull(currentDirection,
                "currentDirection must not be null");
        this.declareUnoVisible = declareUnoVisible;
        this.gameFinished = gameFinished;
        this.winnerId = winnerId;
        this.gameId = gameId;
        this.unoWindowId = unoWindowId;
        this.currentColor = currentColor;
    }

    /**
     * Creates a game snapshot without game or UNO window identifiers.
     *
     * @param localPlayerId the local player's identifier
     * @param activePlayerId the active player's identifier
     * @param localPlayerHand the cards in the local player's hand
     * @param opponents the opponents' information
     * @param topDiscardCard the top card in the discard pile
     * @param drawPileCount the number of cards in the draw pile
     * @param currentDirection the current direction of play
     * @param declareUnoVisible whether the UNO declaration button is visible
     * @param gameFinished whether the game has finished
     * @param winnerId the winner's identifier
     * @param currentColor the current active colour
     * @throws NullPointerException if a required argument is null
     * @throws IllegalArgumentException if the draw pile count is negative
     */
    public InGameSnapshot(
            String localPlayerId,
            String activePlayerId,
            List<Card> localPlayerHand,
            List<PlayerSnapshot> opponents,
            Card topDiscardCard,
            int drawPileCount,
            Direction currentDirection,
            boolean declareUnoVisible,
            boolean gameFinished,
            String winnerId,
            CardColor currentColor) {

        this(localPlayerId, activePlayerId, localPlayerHand,
                opponents, topDiscardCard, drawPileCount,
                currentDirection, declareUnoVisible,
                gameFinished, winnerId, null, null, null);
    }

    public String getLocalPlayerId() {
        return localPlayerId;
    }

    public String getActivePlayerId() {
        return activePlayerId;
    }

    public List<Card> getLocalPlayerHand() {
        return localPlayerHand;
    }

    public List<PlayerSnapshot> getOpponents() {
        return opponents;
    }

    public Card getTopDiscardCard() {
        return topDiscardCard;
    }

    public int getDrawPileCount() {
        return drawPileCount;
    }

    public Direction getCurrentDirection() {
        return currentDirection;
    }

    public boolean isDeclareUnoVisible() {
        return declareUnoVisible;
    }

    public boolean isGameFinished() {
        return gameFinished;
    }

    public String getWinnerId() {
        return winnerId;
    }

    public String getGameId() {
        return gameId;
    }

    public String getUnoWindowId() {
        return unoWindowId;
    }

    public CardColor getCurrentColor() {
        return currentColor;
    }
}
