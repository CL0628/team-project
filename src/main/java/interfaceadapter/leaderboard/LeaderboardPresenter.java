package interfaceadapter.leaderboard;

import entity.LeaderboardEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import usecase.leaderboard.LeaderboardOutputBoundary;
import usecase.leaderboard.LeaderboardOutputData;

/**
 * Turns the ranked players into display text for the leaderboard screen.
 */
public final class LeaderboardPresenter implements LeaderboardOutputBoundary {

    static final int PODIUM_SIZE = 3;
    static final String EMPTY_MESSAGE = "No wins yet. Be the first!";
    static final String UNRANKED = "–";
    static final String LOADING_MESSAGE = "Loading…";

    private final LeaderboardViewModel viewModel;

    /**
     * Creates the presenter.
     *
     * @param viewModel the view model to update
     */
    public LeaderboardPresenter(LeaderboardViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    @Override
    public void prepareLoadingView() {
        viewModel.setState(new LeaderboardState(List.of(), List.of(), null, LOADING_MESSAGE));
    }

    @Override
    public void prepareSuccessView(LeaderboardOutputData outputData) {
        final List<LeaderboardEntry> top = outputData.getTopEntries();
        final LeaderboardEntry me = outputData.getCurrentPlayerEntry();
        final String myId = me == null ? null : me.getPlayerId();

        final List<LeaderboardState.PodiumSlot> podium = new ArrayList<>();
        final List<LeaderboardState.Row> rows = new ArrayList<>();
        for (int i = 0; i < top.size(); i++) {
            final LeaderboardEntry entry = top.get(i);
            if (i < PODIUM_SIZE) {
                podium.add(new LeaderboardState.PodiumSlot(
                        entry.getPlayerId(), winsText(entry.getWins())));
            } else {
                rows.add(new LeaderboardState.Row(
                        rankText(entry), entry.getPlayerId(),
                        String.valueOf(entry.getWins()), entry.getPlayerId().equals(myId)));
            }
        }

        LeaderboardState.Row youRow = null;
        if (me != null && !outputData.isCurrentPlayerInTop()) {
            youRow = new LeaderboardState.Row(rankText(me),
                    "You", String.valueOf(me.getWins()), true);
        }

        final String message = top.isEmpty() ? EMPTY_MESSAGE : null;
        viewModel.setState(new LeaderboardState(podium, rows, youRow, message));
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setState(new LeaderboardState(List.of(), List.of(), null, errorMessage));
    }

    static String winsText(int wins) {
        return wins == 1 ? "1 win" : wins + " wins";
    }

    static String rankText(LeaderboardEntry entry) {
        return entry.isRanked() ? "#" + entry.getRank() : UNRANKED;
    }
}
