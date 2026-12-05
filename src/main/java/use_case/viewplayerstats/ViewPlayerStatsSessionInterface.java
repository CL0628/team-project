package use_case.viewplayerstats;

/**
 * Provides the current login identity for statistics queries.
 */
public interface ViewPlayerStatsSessionInterface {
    /**
     * Returns the currently logged-in player's identifier.
     *
     * @return the player's identifier, or null when nobody is logged in
     */
    String getCurrentPlayerId();
}
