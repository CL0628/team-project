package data_access;

import entity.LeaderboardEntry;
import entity.LeaderboardRanking;
import entity.playerData;
import use_case.leaderboard.LeaderboardDataAccessException;
import use_case.leaderboard.LeaderboardDataAccessInterface;

import java.util.List;
import java.util.function.Supplier;

/**
 * Ranks the players saved on this computer (players.csv). Used when LootLocker isn't set up.
 */
public class LocalLeaderboardDataAccessObject implements LeaderboardDataAccessInterface {

    private final Supplier<List<playerData>> players;

    /**
     * Creates the DAO.
     *
     * @param players supplies every saved player, e.g. playerDataAccessObject::getAllPlayers
     */
    public LocalLeaderboardDataAccessObject(Supplier<List<playerData>> players) {
        this.players = players;
    }

    /** Local wins are already saved in players.csv, so there's nothing extra to record. */
    @Override
    public void submitWins(String playerId, int wins) {
        // Nothing to do.
    }

    @Override
    public List<LeaderboardEntry> getTopEntries(int count) throws LeaderboardDataAccessException {
        final List<LeaderboardEntry> ranked = rankAll();
        return ranked.subList(0, Math.min(count, ranked.size()));
    }

    @Override
    public LeaderboardEntry getEntryForPlayer(String playerId) throws LeaderboardDataAccessException {
        for (LeaderboardEntry entry : rankAll()) {
            if (entry.getPlayerId().equals(playerId)) {
                return entry;
            }
        }
        return null;
    }

    private List<LeaderboardEntry> rankAll() throws LeaderboardDataAccessException {
        try {
            return LeaderboardRanking.rank(players.get());
        }
        catch (IllegalStateException e) {
            throw new LeaderboardDataAccessException("Couldn't read the player file", e);
        }
    }
}
