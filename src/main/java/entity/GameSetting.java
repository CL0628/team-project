package entity;

/**
 * Represents the configuration of a game, used to initialize a new game.
 */

public class GameSetting {
    private int numBots;
    private int cardsDealt;

    /**
     * Creates the configuration used to start a game.
     *
     * @param numBots    the requested number of computer players
     * @param cardsDealt the number of cards initially dealt to each player
     */
    public GameSetting(int numBots, int cardsDealt) {
        this.numBots = numBots;
        this.cardsDealt = cardsDealt;
    }

    public int getNumBots() {
        return numBots;
    }

    public void setNumBots(int numBots) {
        this.numBots = numBots;
    }

    public int getCardsDealt() {
        return cardsDealt;
    }

    public void setCardsDealt(int cardsDealt) {
        this.cardsDealt = cardsDealt;
    }
}
