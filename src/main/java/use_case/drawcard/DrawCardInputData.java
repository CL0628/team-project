package use_case.drawcard;

/**
 * Input data for the Draw Card use case.
 */
public class DrawCardInputData {

    private final String playerId;

    /**
     * Creates a request to draw one card.
     *
     * @param playerId the ID of the player requesting to draw
     */
    public DrawCardInputData(String playerId) {
        this.playerId = playerId;
    }

    public String getPlayerId() {
        return playerId;
    }
}
