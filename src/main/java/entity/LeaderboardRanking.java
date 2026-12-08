package entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The rules for ranking players by games won.
 *
 * <p>More wins is better; players with no wins are not ranked; players with the same
 * number of wins share a rank (1, 2, 2, 4); ties are listed alphabetically by username.</p>
 */
public final class LeaderboardRanking {

    private LeaderboardRanking() {
        // Used through its static method.
    }

    /**
     * Ranks players by wins.
     *
     * @param players every player, in any order
     * @return ranked entries for players with at least one win, best first
     */
    public static List<LeaderboardEntry> rank(List<PlayerData> players) {
        final List<PlayerData> winners = new ArrayList<>();
        for (PlayerData player : players) {
            if (player.getGameWin() > 0) {
                winners.add(player);
            }
        }
        winners.sort(Comparator.comparingInt(PlayerData::getGameWin).reversed()
                .thenComparing(PlayerData::getId, String.CASE_INSENSITIVE_ORDER));

        final List<LeaderboardEntry> entries = new ArrayList<>();
        for (int i = 0; i < winners.size(); i++) {
            final PlayerData player = winners.get(i);
            entries.add(new LeaderboardEntry(i + 1, player.getId(), player.getGameWin()));
        }
        return entries;
    }
}
