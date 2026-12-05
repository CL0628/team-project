package use_case.completegame;

/**
 * Stores a game identifier for a completion request.
 */
public final class CompleteGameInputData {

    /** Identifies the game associated with this request. */
    private final String gameId;

    /**
     * Creates a request containing the supplied game identifier.
     *
     * @param gameId the identifier of the game to complete
     */
    public CompleteGameInputData(String gameId) {
        this.gameId = gameId;
    }

    public String getGameId() {
        return gameId;
    }
}