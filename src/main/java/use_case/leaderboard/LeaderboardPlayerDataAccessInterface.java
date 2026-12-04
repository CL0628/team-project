package use_case.leaderboard;

import entity.playerData;

/**
 * Gives the leaderboard use case a player's saved stats (their local win count).
 */
public interface LeaderboardPlayerDataAccessInterface {

    /**
     * Returns a player's saved data.
     *
     * @param playerId the player's username
     * @return the player's data, or null if there is no such player
     */
    playerData getPlayerData(String playerId);
}
