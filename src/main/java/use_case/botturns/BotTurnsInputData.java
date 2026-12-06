package use_case.botturns;

/**
 * Identifies the game and bot turn to process.
 */
public class BotTurnsInputData {

    private final String gameId;
    private final String localPlayerId;
    private final String expectedPlayerId;

    /**
     * Creates the input data for a bot turn.
     *
     * @param gameId the current game's identifier
     * @param localPlayerId the local player's identifier
     * @param expectedPlayerId the bot expected to take this turn
     */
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
