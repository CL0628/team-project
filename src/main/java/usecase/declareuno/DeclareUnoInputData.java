package usecase.declareuno;

/**
 * The input data for declaring UNO.
 */
public class DeclareUnoInputData {

    private final String playerId;

    /**
     * Creates the input data.
     *
     * @param playerId the ID of the player declaring UNO
     */
    public DeclareUnoInputData(String playerId) {
        this.playerId = playerId;
    }

    public String getPlayerId() {
        return playerId;
    }
}
