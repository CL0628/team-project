package use_case.logout;

/**
 * Defines the session operation required by the Logout use case.
 */
public interface LogoutSessionInterface {

    /**
     * Clears the current player's login identity.
     * Saved accounts and statistics are retained.
     */
    void clearCurrentPlayerId();
}