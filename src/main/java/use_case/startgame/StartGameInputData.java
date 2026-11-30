package use_case.startgame;

public final class StartGameInputData {
    private final String playerId;
    private final int cardsDealt;
    private final int numBots = 3;

    public StartGameInputData(String playerId) {

        this.playerId = playerId;
        this.cardsDealt = 7;
    }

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
