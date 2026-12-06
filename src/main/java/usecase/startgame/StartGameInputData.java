package usecase.startgame;

/**
 * Input data for Start Game Use Case.
 */
public final class StartGameInputData {
    private final String playerId;
    private final int cardsDealt;
    private final int numBots = 3;

    /**
     * Constructor of input data.
     *
     * @param playerId the logged in player who starts a game
     * @param cardsDealt player choice of the number of card dealt at start of the game
     */
    public StartGameInputData(String playerId, int cardsDealt) {
        this.playerId = playerId;
        this.cardsDealt = cardsDealt;
    }

    public String getPlayerId() {
        return playerId;
    }

    public int getCardsDealt() {
        return cardsDealt;
    }

    public int getNumBots() {
        return numBots;
    }
}
