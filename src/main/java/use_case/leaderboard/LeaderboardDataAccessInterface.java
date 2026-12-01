package use_case.leaderboard;

import entity.LeaderboardEntry;

import java.util.List;

/**
 * Where the leaderboard's rankings come from: LootLocker online, or the local player file.
 */
public interface LeaderboardDataAccessInterface {

    /**
     * Records a player's total wins so the rankings include them.
     *
     * @param playerId the player's username
     * @param wins     the player's total games won
     * @throws LeaderboardDataAccessException if the wins can't be saved
     */
    void submitWins(String playerId, int wins) throws LeaderboardDataAccessException;

    /**
     * Returns the best players.
     *
     * @param count how many players to return
     * @return ranked entries, best first
     * @throws LeaderboardDataAccessException if the rankings can't be loaded
     */
    List<LeaderboardEntry> getTopEntries(int count) throws LeaderboardDataAccessException;

    /**
     * Returns one player's ranked entry.
     *
     * @param playerId the player's username
     * @return the player's entry, or null if they aren't ranked
     * @throws LeaderboardDataAccessException if the rankings can't be loaded
     */
    LeaderboardEntry getEntryForPlayer(String playerId) throws LeaderboardDataAccessException;
}
