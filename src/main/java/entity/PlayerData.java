package entity;

/**
 * Represents a player's account and stats.
 */
public class PlayerData {
  // ---------------- id / password ----------------
  private String id;
  private String password;

  // ---------------- data ----------------
  private int gamesPlayed;
  private int gameWin;
  private float winRate;
  private int unoCallsMade;

  /**
   * Creates a player account with no games played.
   *
   * @param id       the player's username
   * @param password the player's password
   * @throws IllegalArgumentException if the id or password is empty
   */
  public PlayerData(String id, String password) {
    setId(id);
    setPassword(password);
  }

  // ---------------- id / password ----------------

  /**
   * Returns the player's username.
   *
   * @return the username
   */
  public String getId() {
    return id;
  }

  /**
   * Sets the player's username.
   *
   * @param id the new username
   * @throws IllegalArgumentException if the id is null or blank
   */
  public void setId(String id) {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("Id cannot be empty.");
    }
    this.id = id;
  }

  /**
   * Returns the player's password.
   *
   * @return the password
   */
  public String getPassword() {
    return password;
  }

  /**
   * Sets the player's password.
   *
   * @param password the new password
   * @throws IllegalArgumentException if the password is null or blank
   */
  public void setPassword(String password) {
    if (password == null || password.isBlank()) {
      throw new IllegalArgumentException("Password cannot be empty.");
    }
    this.password = password;
  }

  // ---------------- data ----------------

  /**
   * Returns how many games the player has played.
   *
   * @return the number of games played
   */
  public int getGamesPlayed() {
    return gamesPlayed;
  }

  /**
   * Sets how many games the player has played.
   *
   * @param gamesPlayed the number of games played
   */
  public void setGamesPlayed(int gamesPlayed) {
    this.gamesPlayed = gamesPlayed;
  }

  /**
   * Returns how many games the player has won.
   *
   * @return the number of games won
   */
  public int getGameWin() {
    return gameWin;
  }

  /**
   * Sets how many games the player has won.
   *
   * @param gameWin the number of games won
   */
  public void setGameWin(int gameWin) {
    this.gameWin = gameWin;
  }

  /**
   * Returns the share of games won, from 0 to 1. The result is not a number
   * (NaN) if no games have been played, so check getGamesPlayed() first.
   *
   * @return games won divided by games played
   */
  public float getWinRate() {
    return (float) gameWin / gamesPlayed;
  }

  /**
   * Returns how many times the player has called UNO.
   *
   * @return the number of UNO calls made
   */
  public int getUnoCallsMade() {
    return unoCallsMade;
  }

  /**
   * Sets how many times the player has called UNO.
   *
   * @param unoCallsMade the number of UNO calls made
   */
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
}