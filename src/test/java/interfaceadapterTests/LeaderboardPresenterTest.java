package interfaceadapterTests;

import entity.LeaderboardEntry;
import interfaceadapter.leaderboard.LeaderboardPresenter;
import interfaceadapter.leaderboard.LeaderboardState;
import interfaceadapter.leaderboard.LeaderboardViewModel;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import usecase.leaderboard.LeaderboardOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests how the Leaderboard presenter turns ranked entries into podium slots and rows.
 */
class LeaderboardPresenterTest {

  private LeaderboardViewModel viewModel;
  private LeaderboardPresenter presenter;
  private int stateChanges;

  @BeforeEach
  void setUp() {
    viewModel = new LeaderboardViewModel();
    presenter = new LeaderboardPresenter(viewModel);
    viewModel.addPropertyChangeListener(event -> stateChanges++);
  }

  @Test
  void loadingClearsTheBoardAndShowsLoadingMessage() {
    presenter.prepareLoadingView();

    final LeaderboardState state = viewModel.getState();
    assertTrue(state.getPodium().isEmpty());
    assertTrue(state.getRows().isEmpty());
    assertNull(state.getYouRow());
    assertEquals("Loading…", state.getMessage());
    assertEquals(1, stateChanges);
  }

  @Test
  void firstThreePlayersGoOnThePodiumInOrder() {
    presenter.prepareSuccessView(output(null, false,
        entry(1, "ab", 3), entry(2, "a", 2), entry(3, "asdf", 2)));

    final List<LeaderboardState.PodiumSlot> podium = viewModel.getState().getPodium();
    assertEquals(3, podium.size());
    assertEquals("ab", podium.get(0).getName());
    assertEquals("3 wins", podium.get(0).getWinsText());
    assertEquals("a", podium.get(1).getName());
    assertEquals("asdf", podium.get(2).getName());
    assertTrue(viewModel.getState().getRows().isEmpty());
    assertNull(viewModel.getState().getMessage());
  }

  @Test
  void playersAfterThePodiumBecomeRowsWithRankText() {
    presenter.prepareSuccessView(output(null, false,
        entry(1, "ab", 3), entry(2, "a", 2), entry(3, "asdf", 2),
        entry(4, "lica", 2), entry(5, "Yunjie Zhu", 1)));

    final List<LeaderboardState.Row> rows = viewModel.getState().getRows();
    assertEquals(2, rows.size());
    assertEquals("#4", rows.get(0).getRankText());
    assertEquals("lica", rows.get(0).getName());
    assertEquals("2", rows.get(0).getWinsText());
    assertEquals("#5", rows.get(1).getRankText());
    assertEquals("Yunjie Zhu", rows.get(1).getName());
    assertEquals("1", rows.get(1).getWinsText());
    assertFalse(rows.get(0).isCurrentPlayer());
  }

  @Test
  void currentPlayerRowInListIsHighlightedAndNoExtraRowIsAdded() {
    final LeaderboardEntry me = entry(4, "lica", 2);
    presenter.prepareSuccessView(output(me, true,
        entry(1, "ab", 3), entry(2, "a", 2), entry(3, "asdf", 2), me));

    final LeaderboardState state = viewModel.getState();
    assertTrue(state.getRows().get(0).isCurrentPlayer());
    assertNull(state.getYouRow());
  }

  @Test
  void currentPlayerOutsideTopGetsAYouRow() {
    final LeaderboardEntry me = entry(12, "judy", 1);
    presenter.prepareSuccessView(output(me, false, entry(1, "ab", 3)));

    final LeaderboardState.Row you = viewModel.getState().getYouRow();
    assertEquals("#12", you.getRankText());
    assertEquals("You", you.getName());
    assertEquals("1", you.getWinsText());
    assertTrue(you.isCurrentPlayer());
  }

  @Test
  void unrankedCurrentPlayerShowsDashInsteadOfRank() {
    final LeaderboardEntry me = new LeaderboardEntry(0, "newbie", 0);
    presenter.prepareSuccessView(output(me, false, entry(1, "ab", 3)));

    assertEquals("–", viewModel.getState().getYouRow().getRankText());
    assertEquals("0", viewModel.getState().getYouRow().getWinsText());
  }

  @Test
  void emptyLeaderboardShowsEmptyMessage() {
    presenter.prepareSuccessView(output(null, false));

    final LeaderboardState state = viewModel.getState();
    assertEquals("No wins yet. Be the first!", state.getMessage());
    assertTrue(state.getPodium().isEmpty());
    assertTrue(state.getRows().isEmpty());
  }

  @Test
  void failShowsTheErrorAndClearsOldResults() {
    presenter.prepareSuccessView(output(null, false, entry(1, "ab", 3)));

    presenter.prepareFailView("Couldn't load the leaderboard. Try again later.");

    final LeaderboardState state = viewModel.getState();
    assertEquals("Couldn't load the leaderboard. Try again later.", state.getMessage());
    assertTrue(state.getPodium().isEmpty());
    assertTrue(state.getRows().isEmpty());
    assertNull(state.getYouRow());
  }

  @Test
  void winsTextUsesSingularForOneWin() {
    presenter.prepareSuccessView(output(null, false,
        entry(1, "ab", 2), entry(2, "a", 1), entry(3, "x", 0)));

    final List<LeaderboardState.PodiumSlot> podium = viewModel.getState().getPodium();
    assertEquals("2 wins", podium.get(0).getWinsText());
    assertEquals("1 win", podium.get(1).getWinsText());
    assertEquals("0 wins", podium.get(2).getWinsText());
  }

  @Test
  void rankTextFormatsRankedAndUnrankedEntries() {
    presenter.prepareSuccessView(output(entry(1, "ab", 3), false));
    assertEquals("#1", viewModel.getState().getYouRow().getRankText());

    presenter.prepareSuccessView(output(new LeaderboardEntry(0, "x", 0), false));
    assertEquals("–", viewModel.getState().getYouRow().getRankText());
  }

  @Test
  void presenterRejectsMissingViewModel() {
    assertThrows(NullPointerException.class, () -> new LeaderboardPresenter(null));
  }

  @Test
  void viewModelStartsEmptyAndRejectsNullState() {
    final LeaderboardViewModel fresh = new LeaderboardViewModel();
    assertTrue(fresh.getState().getPodium().isEmpty());
    assertNull(fresh.getState().getMessage());
    assertThrows(NullPointerException.class, () -> fresh.setState(null));
  }

  @Test
  void removedListenerIsNotNotified() {
    final int[] calls = {0};
    final java.beans.PropertyChangeListener listener = event -> calls[0]++;
    viewModel.addPropertyChangeListener(listener);
    viewModel.removePropertyChangeListener(listener);

    presenter.prepareLoadingView();

    assertEquals(0, calls[0]);
  }

  @Test
  void stateListsCannotBeChangedFromOutside() {
    final List<LeaderboardState.PodiumSlot> podium = new ArrayList<>();
    podium.add(new LeaderboardState.PodiumSlot("ab", "3 wins"));
    final LeaderboardState state = new LeaderboardState(podium, List.of(), null, null);

    podium.clear();

    assertEquals(1, state.getPodium().size());
    assertThrows(UnsupportedOperationException.class, () -> state.getRows().add(null));
  }

  private static LeaderboardEntry entry(int rank, String id, int wins) {
    return new LeaderboardEntry(rank, id, wins);
  }

  private static LeaderboardOutputData output(LeaderboardEntry me, boolean inTop,
                                              LeaderboardEntry... top) {
    return new LeaderboardOutputData(List.of(top), me, inTop);
  }
}
