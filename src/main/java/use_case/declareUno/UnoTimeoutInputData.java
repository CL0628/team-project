package use_case.declareUno;

/**
 * Identifies the UNO declaration window whose timer expired.
 */
public class UnoTimeoutInputData {

    private final String gameId;
    private final String windowId;
    private final String playerId;

    /**
     * Creates the input data for a UNO declaration timeout.
     *
     * @param gameId the current game's identifier
     * @param windowId the expired UNO declaration window's identifier
     * @param playerId the identifier of the player who needed to declare UNO
     */
    public UnoTimeoutInputData(
            String gameId, String windowId, String playerId) {
        this.gameId = gameId;
        this.windowId = windowId;
        this.playerId = playerId;
    }

    public String getGameId() {
        return gameId;
    }

    public String getWindowId() {
        return windowId;
    }

    public String getPlayerId() {
        return playerId;
    }
}
