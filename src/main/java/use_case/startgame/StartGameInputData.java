package use_case.startgame;

public final class StartGameInputData {
    private final String playerId;
    // cardsDealt and numBots set with defaults value for now. Can change if we add a page for
    // modifying these parameters.
    private final int cardsDealt = 5;
    private final int numBots = 3;

    public StartGameInputData(String playerId) {
        this.playerId = playerId;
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
