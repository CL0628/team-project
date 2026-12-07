package entity;

/**
 * Represents a player's account and stats.
 */
public class playerData {
    // ---------------- id / password ----------------
    private String id;
    private String password;

    // ---------------- data ----------------
    private int gamesPlayed;
    private int gameWin;
    private float winRate;
    private int unoCallsMade;

    public playerData(String id, String password) {
        setId(id);
        setPassword(password);
    }

    // ---------------- id / password ----------------
    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Id cannot be empty.");
        }
        this.id = id;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        this.password = password;
    }

    // ---------------- data ----------------
    public int getGamesPlayed() {
        return gamesPlayed;
    }

    public void setGamesPlayed(int gamesPlayed) {
        this.gamesPlayed = gamesPlayed;
    }

    public int getGameWin() {
        return gameWin;
    }

    public void setGameWin(int gameWin) {
        this.gameWin = gameWin;
    }

    public float getWinRate() {
        return (float) gameWin / gamesPlayed;
    }

    public int getUnoCallsMade() {
        return unoCallsMade;
    }

    public void setUnoCallsMade(int unoCallsMade) {
        this.unoCallsMade = unoCallsMade;
    }

    /**
     * Captures the player's current game statistics.
     *
     * @return a snapshot of the current statistics
     */
    public StatsMemento saveStatsSnapshot() {
        return new StatsMemento(gamesPlayed, gameWin);
    }

    /**
     * Restores the player's game statistics from a snapshot.
     *
     * @param snapshot the statistics to restore
     */
    public void restoreStatsSnapshot(StatsMemento snapshot) {
        this.gamesPlayed = snapshot.gamesPlayed;
        this.gameWin = snapshot.gameWin;
    }

    /**
     * Stores the game statistics before a save attempt.
     */
    public static final class StatsMemento {
        private final int gamesPlayed;
        private final int gameWin;

        private StatsMemento(int gamesPlayed, int gameWin) {
            this.gamesPlayed = gamesPlayed;
            this.gameWin = gameWin;
        }
    }

    /**
     * Captures the player's current game statistics.
     *
     * @return a snapshot of the current statistics
     */
    public StatsMemento saveStatsSnapshot() {
        return new StatsMemento(gamesPlayed, gameWin);
    }

    /**
     * Restores the player's game statistics from a snapshot.
     *
     * @param snapshot the statistics to restore
     */
    public void restoreStatsSnapshot(StatsMemento snapshot) {
        this.gamesPlayed = snapshot.gamesPlayed;
        this.gameWin = snapshot.gameWin;
    }

    /**
     * Stores the game statistics before a save attempt.
     */
    public static final class StatsMemento {
        private final int gamesPlayed;
        private final int gameWin;

        private StatsMemento(int gamesPlayed, int gameWin) {
            this.gamesPlayed = gamesPlayed;
            this.gameWin = gameWin;
        }
    }
}