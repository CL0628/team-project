package use_case.completegame;

/**
 * Provides the logged-in player's identity.
 */
public interface CompleteGameSessionInterface {

    /**
     * Returns the currently logged-in player's identifier.
     *
     * @return the player's identifier, or null when nobody is logged in
     */
    String getCurrentPlayerId();
}