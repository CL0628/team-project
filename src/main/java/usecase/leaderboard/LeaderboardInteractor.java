package usecase.leaderboard;

import entity.LeaderboardEntry;
import entity.PlayerData;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Shows the wins leaderboard: records the logged-in player's current wins,
 * then loads the top players and the logged-in player's own rank.
 */
public final class LeaderboardInteractor implements LeaderboardInputBoundary {

    static final String LOAD_FAILED_MESSAGE = "Couldn't load the leaderboard. Try again later.";

    private final LeaderboardDataAccessInterface leaderboard;
    private final LeaderboardPlayerDataAccessInterface players;
    private final LeaderboardSessionInterface session;
    private final LeaderboardOutputBoundary presenter;

    /**
     * Creates the use case.
     *
     * @param leaderboard where the rankings come from
     * @param players     the saved player stats (local win counts)
     * @param session     who is logged in
     * @param presenter   receives the result
     */
    public LeaderboardInteractor(LeaderboardDataAccessInterface leaderboard,
                                 LeaderboardPlayerDataAccessInterface players,
                                 LeaderboardSessionInterface session,
                                 LeaderboardOutputBoundary presenter) {
        this.leaderboard = Objects.requireNonNull(leaderboard);
        this.players = Objects.requireNonNull(players);
        this.session = Objects.requireNonNull(session);
        this.presenter = Objects.requireNonNull(presenter);
    }

    @Override
    public void execute(LeaderboardInputData inputData) {
        presenter.prepareLoadingView();

        final String currentId = session.getCurrentPlayerId();
        final boolean loggedIn = currentId != null && !currentId.isBlank();
        final PlayerData currentPlayer = loggedIn ? players.getPlayerData(currentId) : null;
        final int localWins = currentPlayer == null ? 0 : currentPlayer.getGameWin();
        final int count = Math.max(1, inputData.getCount());

        try {
            if (currentPlayer != null && localWins > 0) {
                leaderboard.submitWins(currentId, localWins);
            }

            List<LeaderboardEntry> top = new ArrayList<>(leaderboard.getTopEntries(count));
            top.sort(Comparator.comparingInt(LeaderboardEntry::getRank));
            if (top.size() > count) {
                top = top.subList(0, count);
            }

            LeaderboardEntry currentEntry =
                    loggedIn ? leaderboard.getEntryForPlayer(currentId) : null;
            if (currentEntry == null
                    && currentPlayer != null) {
                currentEntry = new LeaderboardEntry(0, currentId, localWins);
            }
            final boolean inTop = currentEntry != null && containsPlayer(top, currentId);

            presenter.prepareSuccessView(new LeaderboardOutputData(top, currentEntry, inTop));
        } catch (LeaderboardDataAccessException e) {
            presenter.prepareFailView(LOAD_FAILED_MESSAGE);
        }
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
