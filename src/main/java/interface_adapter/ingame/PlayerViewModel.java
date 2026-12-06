package interface_adapter.ingame;

/**
 * Stores player information displayed in the in-game view.
 */
public class PlayerViewModel {

    private final String playerId;
    private final int handSize;
    private final boolean unoDeclared;

    /**
     * Creates the player view model.
     *
     * @param playerId the player's identifier
     * @param handSize the number of cards in the player's hand
     * @param unoDeclared whether the player has declared UNO
     */
    public PlayerViewModel(
            String playerId,
            int handSize,
            boolean unoDeclared) {

        this.playerId = playerId;
        this.handSize = handSize;
        this.unoDeclared = unoDeclared;
    }

    public String getPlayerId() {
        return playerId;
    }

    public int getHandSize() {
        return handSize;
    }

    public boolean isUnoDeclared() {
        return unoDeclared;
    }
}
