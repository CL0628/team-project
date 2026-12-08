package entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the player account entity and its factory.
 */
class PlayerDataTest {

  @Test
  void newPlayerHasCredentialsAndZeroStats() {
    final playerData player = new playerData("alice", "secret");

    assertEquals("alice", player.getId());
    assertEquals("secret", player.getPassword());
    assertEquals(0, player.getGamesPlayed());
    assertEquals(0, player.getGameWin());
    assertEquals(0, player.getUnoCallsMade());
  }

  @Test
  void emptyIdIsRejected() {
    assertThrows(IllegalArgumentException.class, () -> new playerData(null, "secret"));
    assertThrows(IllegalArgumentException.class, () -> new playerData("", "secret"));
    assertThrows(IllegalArgumentException.class, () -> new playerData("   ", "secret"));
  }

  @Test
  void emptyPasswordIsRejected() {
    assertThrows(IllegalArgumentException.class, () -> new playerData("alice", null));
    assertThrows(IllegalArgumentException.class, () -> new playerData("alice", ""));
    assertThrows(IllegalArgumentException.class, () -> new playerData("alice", "   "));
  }

  @Test
  void settingAnEmptyIdOrPasswordLaterIsRejectedAndKeepsOldValue() {
    final playerData player = new playerData("alice", "secret");

    assertThrows(IllegalArgumentException.class, () -> player.setId(" "));
    assertThrows(IllegalArgumentException.class, () -> player.setPassword(""));

    assertEquals("alice", player.getId());
    assertEquals("secret", player.getPassword());
  }

  @Test
  void statsCanBeUpdated() {
    final playerData player = new playerData("alice", "secret");
    player.setGamesPlayed(10);
    player.setGameWin(4);
    player.setUnoCallsMade(7);

    assertEquals(10, player.getGamesPlayed());
    assertEquals(4, player.getGameWin());
    assertEquals(7, player.getUnoCallsMade());
  }

  @Test
  void winRateIsWinsDividedByGamesPlayed() {
    final playerData player = new playerData("alice", "secret");
    player.setGamesPlayed(8);
    player.setGameWin(2);

    assertEquals(0.25f, player.getWinRate(), 0.0001f);
  }

  @Test
  void snapshotRestoresGamesPlayedAndWins() {
    final playerData player = new playerData("alice", "secret");
    player.setGamesPlayed(5);
    player.setGameWin(2);
    final playerData.StatsMemento snapshot = player.saveStatsSnapshot();

    player.setGamesPlayed(6);
    player.setGameWin(3);
    player.restoreStatsSnapshot(snapshot);

    assertEquals(5, player.getGamesPlayed());
    assertEquals(2, player.getGameWin());
  }

  @Test
  void factoryCreatesSeparatePlayersWithGivenCredentials() {
    final PlayerDataFactory factory = new PlayerDataFactory();

    final playerData first = factory.create("alice", "secret");
    final playerData second = factory.create("alice", "secret");

    assertEquals("alice", first.getId());
    assertEquals("secret", first.getPassword());
    assertNotSame(first, second);
  }
}
