package interface_adapter.ingame;

import entity.Direction;
import entity.card.Card;
import entity.card.CardColor;

import java.util.List;

/**
 * The State information representing the game live in InGameView.
 */
public class InGameState {

    private String localPlayerId = ""; // the player using the InGameView: "you"
    private String activePlayerId = ""; // the player whose turn it currently is.

    private String gameId;
    private String unoWindowId;

    private List<Card> currentPlayerHand = List.of();
    private List<PlayerViewModel> otherPlayers = List.of();

    private Card topDiscardCard;
    private int drawPileCount;

    private Direction currentDirection;

    private String statusMessage;

    private boolean declareUnoVisible; // whether declareUno button is displayed.
    private boolean gameFinished;
    private String winnerId;
    private CardColor currentColor;


    // ------- Getter & setter methods -------

    public String getLocalPlayerId() {
        return localPlayerId;
    }

    public void setLocalPlayerId(String localPlayerId) {
        this.localPlayerId = localPlayerId == null ? "" : localPlayerId;
    }

    public String getActivePlayerId() {
        return activePlayerId;
    }

    public void setActivePlayerId(String activePlayerId) {
        this.activePlayerId = activePlayerId == null ? "" : activePlayerId;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public String getUnoWindowId() {
        return unoWindowId;
    }

    public void setUnoWindowId(String unoWindowId) {
        this.unoWindowId = unoWindowId;
    }

    public List<Card> getCurrentPlayerHand() {
        return currentPlayerHand;
    }

    public void setCurrentPlayerHand(List<Card> currentPlayerHand) {
        this.currentPlayerHand = currentPlayerHand == null
                ? List.of() : List.copyOf(currentPlayerHand);
    }

    public List<PlayerViewModel> getOtherPlayers() {
        return otherPlayers;
    }

    public void setOtherPlayers(List<PlayerViewModel> otherPlayers) {
        this.otherPlayers = otherPlayers == null
                ? List.of() : List.copyOf(otherPlayers);
    }

    public Card getTopDiscardCard() {
        return topDiscardCard;
    }

    public void setTopDiscardCard(Card topDiscardCard) {
        this.topDiscardCard = topDiscardCard;
    }

    public int getDrawPileCount() {
        return drawPileCount;
    }

    public void setDrawPileCount(int drawPileCount) {
        this.drawPileCount = drawPileCount;
    }

    public Direction getCurrentDirection() {
        return currentDirection;
    }

    public void setCurrentDirection(Direction currentDirection) {
        this.currentDirection = currentDirection;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }

    public boolean isDeclareUnoVisible() {
        return declareUnoVisible;
    }

    public void setDeclareUnoVisible(boolean declareUnoVisible) {
        this.declareUnoVisible = declareUnoVisible;
    }

    public boolean isGameFinished() {
        return gameFinished;
    }

    public void setGameFinished(boolean gameFinished) {
        this.gameFinished = gameFinished;
    }

    public String getWinnerId() {
        return winnerId;
    }

    public void setWinnerId(String winnerId) {
        this.winnerId = winnerId;
    }

    public CardColor getCurrentColor() {
        return currentColor;
    }

    public void setCurrentColor(CardColor currentColor) {
        this.currentColor = currentColor;
    }
}
