package use_case.completegame;

import entity.playerData;

/**
 * Provides access to player accounts for recording game results.
 */
public interface CompleteGamePlayerDataAccessInterface {

    /**
     * Returns the account associated with the player's ID.
     */
    playerData getPlayerData(String playerId);

    /**
     * Saves the updated player account.
     */
    void save(playerData player);
}