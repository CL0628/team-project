package use_case.ingame;

import java.util.Objects;

/**
 * Immutable, presentation-neutral information about a non-local player.
 */
public final class PlayerSnapshot {
    private final String playerId;
    private final int handSize;
    private final boolean unoDeclared;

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
