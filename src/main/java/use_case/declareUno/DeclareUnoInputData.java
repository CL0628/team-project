package use_case.declareUno;

/**
 * The input data for declaring UNO.
 */
public class DeclareUnoInputData {

    private final String playerID;

    /**
     * Creates the input data.
     *
     * @param playerID the ID of the player declaring UNO
     */
    public DeclareUnoInputData(String playerID) {
        this.playerID = playerID;
    }

    public String getPlayerID() {
        return playerID;
    }
}
