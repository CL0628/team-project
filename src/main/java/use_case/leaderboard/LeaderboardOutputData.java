package use_case.leaderboard;

import entity.LeaderboardEntry;

import java.util.List;

/**
 * The result of the View Leaderboard use case, before any formatting.
 */
public final class LeaderboardOutputData {

    private final List<LeaderboardEntry> topEntries;
    private final LeaderboardEntry currentPlayerEntry;
    private final boolean currentPlayerInTop;

    /**
     * Creates the result.
     *
     * @param topEntries         the top players, best first
     * @param currentPlayerEntry the logged-in player's entry, or null if nobody is logged in
     * @param currentPlayerInTop true if the logged-in player is already in topEntries
     */
    public LeaderboardOutputData(List<LeaderboardEntry> topEntries,
                                 LeaderboardEntry currentPlayerEntry,
                                 boolean currentPlayerInTop) {
        this.topEntries = List.copyOf(topEntries);
        this.currentPlayerEntry = currentPlayerEntry;
        this.currentPlayerInTop = currentPlayerInTop;
    }

    public List<LeaderboardEntry> getTopEntries() {
        return topEntries;
    }

    public LeaderboardEntry getCurrentPlayerEntry() {
        return currentPlayerEntry;
    }

    public boolean isCurrentPlayerInTop() {
        return currentPlayerInTop;
    }
}
