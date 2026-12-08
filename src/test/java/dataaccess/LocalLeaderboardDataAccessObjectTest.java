package dataaccess;

import entity.LeaderboardEntry;
import entity.playerData;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import usecase.leaderboard.LeaderboardDataAccessException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the offline leaderboard that ranks players from players.csv.
 */
class LocalLeaderboardDataAccessObjectTest {

  private final List<playerData> players = new ArrayList<>();
  private final LocalLeaderboardDataAccessObject dao =
      new LocalLeaderboardDataAccessObject(() -> new ArrayList<>(players));

  @Test
  void topEntriesAreRankedAndLimitedToCount() throws LeaderboardDataAccessException {
    players.add(player("lica", 2));
    players.add(player("ab", 3));
    players.add(player("asdf", 1));

    final List<LeaderboardEntry> top = dao.getTopEntries(2);

    assertEquals(2, top.size());
    assertEquals("ab", top.get(0).getPlayerId());
    assertEquals(1, top.get(0).getRank());
    assertEquals("lica", top.get(1).getPlayerId());
  }

  @Test
  void countLargerThanPlayerListReturnsEveryWinner() throws LeaderboardDataAccessException {
    players.add(player("ab", 3));
    players.add(player("newbie", 0));

    assertEquals(1, dao.getTopEntries(9).size());
  }

  @Test
  void entryForPlayerHasTheirRank() throws LeaderboardDataAccessException {
    players.add(player("ab", 3));
    players.add(player("lica", 2));

    final LeaderboardEntry entry = dao.getEntryForPlayer("lica");

    assertEquals(2, entry.getRank());
    assertEquals(2, entry.getWins());
  }

  @Test
  void playerWithoutWinsOrUnknownPlayerHasNoEntry() throws LeaderboardDataAccessException {
    players.add(player("newbie", 0));

    assertNull(dao.getEntryForPlayer("newbie"));
    assertNull(dao.getEntryForPlayer("nobody"));
  }

  @Test
  void latestWinsAreUsedEveryTime() throws LeaderboardDataAccessException {
    final playerData lica = player("lica", 1);
    players.add(player("ab", 3));
    players.add(lica);
    assertEquals(2, dao.getEntryForPlayer("lica").getRank());

    lica.setGameWin(5);

    assertEquals(1, dao.getEntryForPlayer("lica").getRank());
  }

  @Test
  void submitWinsChangesNothing() throws LeaderboardDataAccessException {
    players.add(player("ab", 3));

    dao.submitWins("ab", 99);

    assertEquals(3, dao.getTopEntries(9).get(0).getWins());
  }

  @Test
  void unreadablePlayerFileBecomesLeaderboardError() {
    final IllegalStateException cause = new IllegalStateException("bad csv");
    final LocalLeaderboardDataAccessObject broken = new LocalLeaderboardDataAccessObject(() -> {
      throw cause;
    });

    final LeaderboardDataAccessException error =
        assertThrows(LeaderboardDataAccessException.class, () -> broken.getTopEntries(9));
    assertSame(cause, error.getCause());
    assertThrows(LeaderboardDataAccessException.class, () -> broken.getEntryForPlayer("ab"));
  }

  private static playerData player(String id, int wins) {
    final playerData player = new playerData(id, "pw");
    player.setGameWin(wins);
    return player;
  }
}
