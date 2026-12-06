package use_case.ingame;

import java.util.Objects;

/**
 * Immutable, presentation-neutral information about a non-local player.
 */
public final class PlayerSnapshot {
    private final String playerId;
    private final int handSize;
    private final boolean unoDeclared;

    /**
     * Creates a snapshot of a player's information.
     *
     * @param playerId the player's identifier
     * @param handSize the number of cards in the player's hand
     * @param unoDeclared whether the player has declared UNO
     * @throws NullPointerException if the player identifier is null
     * @throws IllegalArgumentException if the hand size is negative
     */
    public PlayerSnapshot(String playerId, int handSize, boolean unoDeclared) {
        this.playerId = Objects.requireNonNull(playerId, "playerId must not be null");
        if (handSize < 0) {
            throw new IllegalArgumentException("handSize must not be negative");
        }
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
