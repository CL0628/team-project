package use_case.viewplayerstats;

import entity.playerData;

/**
 * Provides player account data required by statistics queries.
 */
public interface ViewPlayerStatsDataAccessInterface {

    /**
     * Returns the account associated with the supplied player identifier.
     *
     * @param playerId the identifier of the player to find
     * @return the player's account, or null if no account exists
     */
    playerData getPlayerData(String playerId);
}