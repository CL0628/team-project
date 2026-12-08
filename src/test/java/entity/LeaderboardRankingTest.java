package entity;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the ranking rules and the leaderboard entry entity.
 */
class LeaderboardRankingTest {

  @Test
  void playersAreOrderedByMostWins() {
    final List<LeaderboardEntry> ranked = LeaderboardRanking.rank(List.of(
        player("low", 1), player("high", 5), player("mid", 3)));

    assertEquals(List.of("high", "mid", "low"), ids(ranked));
    assertEquals(List.of(1, 2, 3), ranks(ranked));
    assertEquals(5, ranked.get(0).getWins());
  }

  @Test
  void tiedPlayersGetConsecutiveRanksInAlphabeticalOrder() {
    final List<LeaderboardEntry> ranked = LeaderboardRanking.rank(List.of(
        player("lica", 2), player("ab", 3), player("Yunjie Zhu", 1),
        player("asdf", 2), player("a", 2)));

    assertEquals(List.of("ab", "a", "asdf", "lica", "Yunjie Zhu"), ids(ranked));
    assertEquals(List.of(1, 2, 3, 4, 5), ranks(ranked));
  }

  @Test
  void alphabeticalTieBreakIgnoresCase() {
    final List<LeaderboardEntry> ranked = LeaderboardRanking.rank(List.of(
        player("bob", 1), player("Alice", 1), player("carl", 1)));

    assertEquals(List.of("Alice", "bob", "carl"), ids(ranked));
  }

  @Test
  void playersWithNoWinsAreLeftOut() {
    final List<LeaderboardEntry> ranked = LeaderboardRanking.rank(List.of(
        player("winner", 1), player("newbie", 0)));

    assertEquals(List.of("winner"), ids(ranked));
  }

  @Test
  void noPlayersOrNoWinnersGivesEmptyList() {
    assertTrue(LeaderboardRanking.rank(List.of()).isEmpty());
    assertTrue(LeaderboardRanking.rank(List.of(player("a", 0), player("b", 0))).isEmpty());
  }

  @Test
  void rankingDoesNotChangeTheInputList() {
    final List<playerData> input = new ArrayList<>(List.of(player("low", 1), player("high", 5)));

    LeaderboardRanking.rank(input);

    assertEquals("low", input.get(0).getId());
    assertEquals(2, input.size());
  }

  @Test
  void entryWithPositiveRankIsRanked() {
    final LeaderboardEntry entry = new LeaderboardEntry(3, "asdf", 2);
    assertEquals(3, entry.getRank());
    assertEquals("asdf", entry.getPlayerId());
    assertEquals(2, entry.getWins());
    assertTrue(entry.isRanked());
  }

  @Test
  void entryWithRankZeroIsUnranked() {
    assertFalse(new LeaderboardEntry(0, "newbie", 0).isRanked());
  }

  @Test
  void entryRejectsInvalidValues() {
    assertThrows(IllegalArgumentException.class, () -> new LeaderboardEntry(-1, "a", 0));
    assertThrows(IllegalArgumentException.class, () -> new LeaderboardEntry(1, "a", -1));
    assertThrows(IllegalArgumentException.class, () -> new LeaderboardEntry(1, null, 0));
    assertThrows(IllegalArgumentException.class, () -> new LeaderboardEntry(1, "  ", 0));
  }

  private static playerData player(String id, int wins) {
    final playerData player = new playerData(id, "pw");
    player.setGameWin(wins);
    return player;
  }

  private static List<String> ids(List<LeaderboardEntry> entries) {
    final List<String> ids = new ArrayList<>();
    for (LeaderboardEntry entry : entries) {
      ids.add(entry.getPlayerId());
    }
    return ids;
  }

  private static List<Integer> ranks(List<LeaderboardEntry> entries) {
    final List<Integer> ranks = new ArrayList<>();
    for (LeaderboardEntry entry : entries) {
      ranks.add(entry.getRank());
    }
    return ranks;
  }
}
