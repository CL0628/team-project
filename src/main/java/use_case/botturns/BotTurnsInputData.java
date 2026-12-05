package use_case.botturns;

/**
 * Identifies the game and bot turn to process.
 */
public class BotTurnsInputData {

    private final String gameId;
    private final String localPlayerId;
    private final String expectedPlayerId;

    public BotTurnsInputData(String gameId,
                             String localPlayerId,
                             String expectedPlayerId) {
        this.gameId = gameId;
        this.localPlayerId = localPlayerId;
        this.expectedPlayerId = expectedPlayerId;
    }

    public String getGameId() {
        return gameId;
    }

    public String getLocalPlayerId() {
        return localPlayerId;
    }

    public String getExpectedPlayerId() {
        return expectedPlayerId;
    }
}
