package use_case.completegame;

/**
 * Contains the result of a successfully completed game.
 */
public final class CompleteGameOutputData {

    /** Identifies the completed game. */
    private final String gameId;

    /** Identifies the player who won the game. */
    private final String winnerId;

    /** Indicates whether the logged-in player won the game. */
    private final boolean playerWon;

    /**
     * Creates an output snapshot for a completed game.
     *
     * @param gameId the identifier of the completed game
     * @param winnerId the winning player's identifier
     * @param playerWon whether the logged-in player won the game
     */
    public CompleteGameOutputData(
            String gameId, String winnerId, boolean playerWon) {
        this.gameId = gameId;
        this.winnerId = winnerId;
        this.playerWon = playerWon;
    }

    public String getGameId() {
        return gameId;
    }

    public String getWinnerId() {
        return winnerId;
    }

    /**
     * Returns whether the logged-in player won the completed game.
     *
     * @return true if the logged-in player won, otherwise false
     */
    public boolean hasPlayerWon() {
        return playerWon;
    }
}