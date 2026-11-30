package use_case.leaderboard;

import entity.playerData;

import java.util.List;

/**
 * What the leaderboard use case needs from storage.
 */
public interface LeaderboardDataAccessInterface {

    /**
     * Returns every saved player.
     *
     * @return all players, in any order
     * @throws IllegalStateException if the players can't be loaded
     */
    List<playerData> getAllPlayers();
}
