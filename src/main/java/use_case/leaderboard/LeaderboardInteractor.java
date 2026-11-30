package use_case.leaderboard;

import entity.LeaderboardEntry;
import entity.playerData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Ranks players by games won and finds the logged-in player's own rank.
 *
 * <p>Ranking rules: more wins is better; players with no wins are not ranked;
 * players with the same number of wins share a rank (1, 2, 2, 4); ties are listed
 * alphabetically by username.</p>
 */
public final class LeaderboardInteractor implements LeaderboardInputBoundary {

    static final String LOAD_FAILED_MESSAGE = "Unable to load the leaderboard.";

    private final LeaderboardDataAccessInterface dataAccess;
    private final LeaderboardSessionInterface session;
    private final LeaderboardOutputBoundary presenter;

    /**
     * Creates the use case.
     *
     * @param dataAccess where the players are stored
     * @param session    who is logged in
     * @param presenter  receives the result
     */
    public LeaderboardInteractor(LeaderboardDataAccessInterface dataAccess,
                                 LeaderboardSessionInterface session,
                                 LeaderboardOutputBoundary presenter) {
        this.dataAccess = Objects.requireNonNull(dataAccess);
        this.session = Objects.requireNonNull(session);
        this.presenter = Objects.requireNonNull(presenter);
    }

    @Override
    public void execute(LeaderboardInputData inputData) {
        final List<playerData> players;
        try {
            players = dataAccess.getAllPlayers();
        }
        catch (IllegalStateException e) {
            presenter.prepareFailView(LOAD_FAILED_MESSAGE);
            return;
        }

        final List<LeaderboardEntry> ranked = rank(players);
        final int count = Math.max(1, inputData.getCount());
        final List<LeaderboardEntry> top = ranked.subList(0, Math.min(count, ranked.size()));

        final String currentId = session.getCurrentPlayerId();
        final LeaderboardEntry currentEntry = findCurrentPlayer(currentId, ranked, players);
        final boolean inTop = currentEntry != null && containsPlayer(top, currentId);

        presenter.prepareSuccessView(new LeaderboardOutputData(top, currentEntry, inTop));
    }

    /** Sorts players with at least one win and gives them ranks, sharing a rank on ties. */
    static List<LeaderboardEntry> rank(List<playerData> players) {
        final List<playerData> winners = new ArrayList<>();
        for (playerData player : players) {
            if (player.getGameWin() > 0) {
                winners.add(player);
            }
        }
        winners.sort(Comparator.comparingInt(playerData::getGameWin).reversed()
                .thenComparing(playerData::getId, String.CASE_INSENSITIVE_ORDER));

        final List<LeaderboardEntry> entries = new ArrayList<>();
        int rank = 0;
        int previousWins = -1;
        for (int i = 0; i < winners.size(); i++) {
            final playerData player = winners.get(i);
            if (player.getGameWin() != previousWins) {
                rank = i + 1;
                previousWins = player.getGameWin();
            }
            entries.add(new LeaderboardEntry(rank, player.getId(), player.getGameWin()));
        }
        return entries;
    }

    private static LeaderboardEntry findCurrentPlayer(String currentId,
                                                      List<LeaderboardEntry> ranked,
                                                      List<playerData> players) {
        if (currentId == null || currentId.isBlank()) {
            return null;
        }
        for (LeaderboardEntry entry : ranked) {
            if (entry.getPlayerId().equals(currentId)) {
                return entry;
            }
        }
        for (playerData player : players) {
            if (player.getId().equals(currentId)) {
                return new LeaderboardEntry(0, currentId, player.getGameWin());
            }
        }
        return null;
    }

    private static boolean containsPlayer(List<LeaderboardEntry> entries, String playerId) {
        for (LeaderboardEntry entry : entries) {
            if (entry.getPlayerId().equals(playerId)) {
                return true;
            }
        }
        return false;
    }
}
