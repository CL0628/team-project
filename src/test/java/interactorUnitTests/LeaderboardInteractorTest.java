package interactorUnitTests;

import entity.LeaderboardEntry;
import entity.PlayerData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import usecase.leaderboard.LeaderboardDataAccessException;
import usecase.leaderboard.LeaderboardDataAccessInterface;
import usecase.leaderboard.LeaderboardInputData;
import usecase.leaderboard.LeaderboardInteractor;
import usecase.leaderboard.LeaderboardOutputBoundary;
import usecase.leaderboard.LeaderboardOutputData;
import usecase.leaderboard.LeaderboardPlayerDataAccessInterface;
import usecase.leaderboard.LeaderboardSessionInterface;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the Leaderboard use case, using fake data access objects
 * and a presenter that records every call in order.
 */
class LeaderboardInteractorTest {

  private static final String LOAD_FAILED = "Couldn't load the leaderboard. Try again later.";

  private final FakeLeaderboard leaderboard = new FakeLeaderboard();
  private final Map<String, PlayerData> savedPlayers = new HashMap<>();
  private final LeaderboardPlayerDataAccessInterface players = savedPlayers::get;
  private String currentPlayerId;
  private final LeaderboardSessionInterface session = () -> currentPlayerId;
  private final RecordingPresenter presenter = new RecordingPresenter();
  private final LeaderboardInteractor interactor =
      new LeaderboardInteractor(leaderboard, players, session, presenter);

  @Test
  void showsLoadingBeforeResult() {
    leaderboard.top.add(new LeaderboardEntry(1, "ab", 3));

    interactor.execute(new LeaderboardInputData(9));

    assertEquals(List.of("loading", "success"), presenter.calls);
  }

  @Test
  void loggedOutUserSeesTopListWithoutOwnRow() {
    leaderboard.top.add(new LeaderboardEntry(1, "ab", 3));
    leaderboard.top.add(new LeaderboardEntry(2, "asdf", 2));

    interactor.execute(new LeaderboardInputData(9));

    final LeaderboardOutputData output = presenter.success;
    assertNotNull(output);
    assertEquals(2, output.getTopEntries().size());
    assertNull(output.getCurrentPlayerEntry());
    assertFalse(output.isCurrentPlayerInTop());
    assertTrue(leaderboard.submitted.isEmpty(), "Nothing should be submitted when logged out");
    assertEquals(0, leaderboard.entryLookups);
  }

  @Test
  void blankSessionIdCountsAsLoggedOut() {
    currentPlayerId = "  ";

    interactor.execute(new LeaderboardInputData(9));

    assertNull(presenter.success.getCurrentPlayerEntry());
    assertEquals(0, leaderboard.entryLookups);
  }

  @Test
  void loggedInPlayerWithWinsSubmitsTheirLocalWins() {
    login("judy", 4);
    leaderboard.entries.put("judy", new LeaderboardEntry(1, "judy", 4));
    leaderboard.top.add(new LeaderboardEntry(1, "judy", 4));

    interactor.execute(new LeaderboardInputData(9));

    assertEquals(List.of("judy=4"), leaderboard.submitted);
  }

  @Test
  void winsAreSubmittedBeforeTheListIsLoaded() {
    login("judy", 4);

    interactor.execute(new LeaderboardInputData(9));

    assertEquals("submit", leaderboard.calls.get(0));
    assertEquals("top", leaderboard.calls.get(1));
  }

  @Test
  void playerWithNoWinsIsNotSubmittedAndShowsAsUnranked() {
    login("newbie", 0);
    leaderboard.top.add(new LeaderboardEntry(1, "ab", 3));

    interactor.execute(new LeaderboardInputData(9));

    assertTrue(leaderboard.submitted.isEmpty());
    final LeaderboardEntry me = presenter.success.getCurrentPlayerEntry();
    assertNotNull(me);
    assertEquals("newbie", me.getPlayerId());
    assertEquals(0, me.getRank());
    assertFalse(me.isRanked());
    assertFalse(presenter.success.isCurrentPlayerInTop());
  }

  @Test
  void playerInTopListIsFlaggedAsInTop() {
    login("asdf", 2);
    leaderboard.top.add(new LeaderboardEntry(1, "ab", 3));
    leaderboard.top.add(new LeaderboardEntry(2, "asdf", 2));
    leaderboard.entries.put("asdf", new LeaderboardEntry(2, "asdf", 2));

    interactor.execute(new LeaderboardInputData(9));

    assertTrue(presenter.success.isCurrentPlayerInTop());
    assertEquals(2, presenter.success.getCurrentPlayerEntry().getRank());
  }

  @Test
  void rankedPlayerOutsideTopListIsNotFlaggedAsInTop() {
    login("yunjie", 1);
    leaderboard.top.add(new LeaderboardEntry(1, "ab", 3));
    leaderboard.entries.put("yunjie", new LeaderboardEntry(5, "yunjie", 1));

    interactor.execute(new LeaderboardInputData(1));

    assertFalse(presenter.success.isCurrentPlayerInTop());
    assertEquals(5, presenter.success.getCurrentPlayerEntry().getRank());
  }

  @Test
  void topEntriesAreSortedByRank() {
    leaderboard.top.add(new LeaderboardEntry(3, "lica", 2));
    leaderboard.top.add(new LeaderboardEntry(1, "ab", 3));
    leaderboard.top.add(new LeaderboardEntry(2, "asdf", 2));

    interactor.execute(new LeaderboardInputData(9));

    final List<LeaderboardEntry> top = presenter.success.getTopEntries();
    assertEquals("ab", top.get(0).getPlayerId());
    assertEquals("asdf", top.get(1).getPlayerId());
    assertEquals("lica", top.get(2).getPlayerId());
  }

  @Test
  void extraEntriesFromDataAccessAreCutToRequestedCount() {
    leaderboard.ignoreCount = true;
    for (int i = 1; i <= 5; i++) {
      leaderboard.top.add(new LeaderboardEntry(i, "p" + i, 10 - i));
    }

    interactor.execute(new LeaderboardInputData(3));

    assertEquals(3, presenter.success.getTopEntries().size());
    assertEquals(3, leaderboard.lastRequestedCount);
  }

  @Test
  void countBelowOneIsTreatedAsOne() {
    interactor.execute(new LeaderboardInputData(0));
    assertEquals(1, leaderboard.lastRequestedCount);

    interactor.execute(new LeaderboardInputData(-5));
    assertEquals(1, leaderboard.lastRequestedCount);
  }

  @Test
  void sessionPlayerMissingFromSavedPlayersIsNotSubmitted() {
    currentPlayerId = "ghost";

    interactor.execute(new LeaderboardInputData(9));

    assertTrue(leaderboard.submitted.isEmpty());
    assertNull(presenter.success.getCurrentPlayerEntry());
  }

  @Test
  void submitFailureShowsErrorMessage() {
    login("judy", 4);
    leaderboard.failOn = "submit";

    interactor.execute(new LeaderboardInputData(9));

    assertFailed();
  }

  @Test
  void topListFailureShowsErrorMessage() {
    leaderboard.failOn = "top";

    interactor.execute(new LeaderboardInputData(9));

    assertFailed();
  }

  @Test
  void ownEntryFailureShowsErrorMessage() {
    login("judy", 4);
    leaderboard.failOn = "entry";

    interactor.execute(new LeaderboardInputData(9));

    assertFailed();
  }

  @Test
  void nullDependenciesAreRejected() {
    assertThrows(NullPointerException.class,
        () -> new LeaderboardInteractor(null, players, session, presenter));
    assertThrows(NullPointerException.class,
        () -> new LeaderboardInteractor(leaderboard, null, session, presenter));
    assertThrows(NullPointerException.class,
        () -> new LeaderboardInteractor(leaderboard, players, null, presenter));
    assertThrows(NullPointerException.class,
        () -> new LeaderboardInteractor(leaderboard, players, session, null));
  }

  @Test
  void outputDataCannotBeChangedAfterCreation() {
    final List<LeaderboardEntry> source = new ArrayList<>();
    source.add(new LeaderboardEntry(1, "ab", 3));
    final LeaderboardOutputData output = new LeaderboardOutputData(source, null, false);

    source.add(new LeaderboardEntry(2, "asdf", 2));

    assertEquals(1, output.getTopEntries().size());
    assertThrows(UnsupportedOperationException.class,
        () -> output.getTopEntries().add(new LeaderboardEntry(3, "x", 1)));
  }

  private void login(String id, int wins) {
    final PlayerData player = new PlayerData(id, "pw");
    player.setGameWin(wins);
    savedPlayers.put(id, player);
    currentPlayerId = id;
  }

  private void assertFailed() {
    assertEquals(List.of("loading", "fail"), presenter.calls);
    assertEquals(LOAD_FAILED, presenter.failMessage);
    assertNull(presenter.success);
  }

  private static final class FakeLeaderboard implements LeaderboardDataAccessInterface {
    private final List<LeaderboardEntry> top = new ArrayList<>();
    private final Map<String, LeaderboardEntry> entries = new HashMap<>();
    private final List<String> submitted = new ArrayList<>();
    private final List<String> calls = new ArrayList<>();
    private String failOn;
    private boolean ignoreCount;
    private int lastRequestedCount;
    private int entryLookups;

    @Override
    public void submitWins(String playerId, int wins) throws LeaderboardDataAccessException {
      calls.add("submit");
      failIf("submit");
      submitted.add(playerId + "=" + wins);
    }

    @Override
    public List<LeaderboardEntry> getTopEntries(int count) throws LeaderboardDataAccessException {
      calls.add("top");
      failIf("top");
      lastRequestedCount = count;
      if (ignoreCount) {
        return new ArrayList<>(top);
      }
      return new ArrayList<>(top.subList(0, Math.min(count, top.size())));
    }

    @Override
    public LeaderboardEntry getEntryForPlayer(String playerId) throws LeaderboardDataAccessException {
      calls.add("entry");
      entryLookups++;
      failIf("entry");
      return entries.get(playerId);
    }

    private void failIf(String step) throws LeaderboardDataAccessException {
      if (step.equals(failOn)) {
        throw new LeaderboardDataAccessException("fake failure at " + step);
      }
    }
  }

  private static final class RecordingPresenter implements LeaderboardOutputBoundary {
    private final List<String> calls = new ArrayList<>();
    private LeaderboardOutputData success;
    private String failMessage;

    @Override
    public void prepareLoadingView() {
      calls.add("loading");
    }

    @Override
    public void prepareSuccessView(LeaderboardOutputData outputData) {
      calls.add("success");
      success = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      calls.add("fail");
      failMessage = errorMessage;
    }
  }
}
