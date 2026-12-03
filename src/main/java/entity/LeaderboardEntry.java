package entity;

/**
 * One player's position on the wins leaderboard.
 * A rank of 0 means the player has no wins yet, so they aren't ranked.
 */
public final class LeaderboardEntry {

    private final int rank;
    private final String playerId;
    private final int wins;

    /**
     * Creates an entry.
     *
     * @param rank     the player's rank (1 is best), or 0 if unranked
     * @param playerId the player's username
     * @param wins     the number of games the player has won
     */
    public LeaderboardEntry(int rank, String playerId, int wins) {
        if (rank < 0) {
            throw new IllegalArgumentException("Rank cannot be negative.");
        }
        if (wins < 0) {
            throw new IllegalArgumentException("Wins cannot be negative.");
        }
        if (playerId == null || playerId.isBlank()) {
            throw new IllegalArgumentException("Player id cannot be empty.");
        }
        this.rank = rank;
        this.playerId = playerId;
        this.wins = wins;
    }

    public int getRank() {
        return rank;
    }

    public String getPlayerId() {
        return playerId;
    }

    public int getWins() {
        return wins;
    }

    /**
     * Checks whether the player has a rank.
     *
     * @return true if the player has at least one win and so has a rank
     */
    public boolean isRanked() {
        return rank > 0;
    }
}
