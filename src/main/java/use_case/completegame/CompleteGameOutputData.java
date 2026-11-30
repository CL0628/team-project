package use_case.completegame;

/**
 * Contains the result of a successfully completed game.
 */
public final class CompleteGameOutputData {

    private final String gameId;
    private final String winnerId;
    private final boolean playerWon;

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

    public boolean hasPlayerWon() {
        return playerWon;
    }
}