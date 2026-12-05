package use_case.completegame;

import entity.playerData;

/**
 * Provides access to player accounts for recording game results.
 */
public interface CompleteGamePlayerDataAccessInterface {

    /**
     * Returns the account associated with the player's identifier.
     *
     * @param playerId the identifier of the player to find
     * @return the player's account, or null if no account exists
     */
    playerData getPlayerData(String playerId);

    /**
     * Saves the updated player account.
     *
     * @param player the account containing the updated statistics
     * @throws IllegalStateException if the account cannot be saved
     */
    void save(playerData player);
}