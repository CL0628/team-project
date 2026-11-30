package use_case.completegame;

/**
 * Identifies the game to be completed.
 */
public final class CompleteGameInputData {

    private final String gameId;

    public CompleteGameInputData(String gameId) {
        this.gameId = gameId;
    }

    public String getGameId() {
        return gameId;
    }
}