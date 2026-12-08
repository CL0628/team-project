package dataaccess;

import entity.playerData;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the account and session parts of the CSV player data access object
 * that sign up, log in, log out and the leaderboard rely on.
 */
class FilePlayerDataAccessObjectAccountTest {

  private static final String HEADER = "username,password,games_played,game_win,uno_calls_made";

  @Test
  void missingFileIsCreatedWithJustTheHeader(@TempDir Path dir) throws IOException {
    final Path file = dir.resolve("players.csv");

    new FilePlayerDataAccessObject(file.toString());

    assertEquals(List.of(HEADER), Files.readAllLines(file, StandardCharsets.UTF_8));
  }

  @Test
  void emptyFileIsTreatedAsNew(@TempDir Path dir) throws IOException {
    final Path file = dir.resolve("players.csv");
    Files.createFile(file);

    final FilePlayerDataAccessObject dao = new FilePlayerDataAccessObject(file.toString());

    assertTrue(dao.getAllPlayers().isEmpty());
    assertEquals(List.of(HEADER), Files.readAllLines(file, StandardCharsets.UTF_8));
  }

  @Test
  void savedAccountExistsAndSurvivesReopening(@TempDir Path dir) {
    final String file = dir.resolve("players.csv").toString();
    final FilePlayerDataAccessObject dao = new FilePlayerDataAccessObject(file);

    assertFalse(dao.existsById("alice"));
    dao.save(new playerData("alice", "secret"));
    assertTrue(dao.existsById("alice"));

    final FilePlayerDataAccessObject reopened = new FilePlayerDataAccessObject(file);
    assertTrue(reopened.existsById("alice"));
    assertEquals("secret", reopened.getPlayerData("alice").getPassword());
  }

  @Test
  void usernamesAndPasswordsWithCommasAndSpacesSurviveReopening(@TempDir Path dir) {
    final String file = dir.resolve("players.csv").toString();
    final FilePlayerDataAccessObject dao = new FilePlayerDataAccessObject(file);

    dao.save(new playerData("Yunjie Zhu", "a,b,c %20 é"));

    final playerData loaded = new FilePlayerDataAccessObject(file).getPlayerData("Yunjie Zhu");
    assertEquals("Yunjie Zhu", loaded.getId());
    assertEquals("a,b,c %20 é", loaded.getPassword());
  }

  @Test
  void unknownUserReturnsNull(@TempDir Path dir) {
    final FilePlayerDataAccessObject dao =
        new FilePlayerDataAccessObject(dir.resolve("players.csv").toString());
    assertNull(dao.getPlayerData("nobody"));
  }

  @Test
  void getAllPlayersKeepsSaveOrderAndReturnsACopy(@TempDir Path dir) {
    final FilePlayerDataAccessObject dao =
        new FilePlayerDataAccessObject(dir.resolve("players.csv").toString());
    dao.save(new playerData("b", "pw"));
    dao.save(new playerData("a", "pw"));

    final List<playerData> all = dao.getAllPlayers();
    assertEquals("b", all.get(0).getId());
    assertEquals("a", all.get(1).getId());

    all.clear();
    assertEquals(2, dao.getAllPlayers().size());
  }

  @Test
  void sessionCanBeSetReadAndCleared(@TempDir Path dir) {
    final FilePlayerDataAccessObject dao =
        new FilePlayerDataAccessObject(dir.resolve("players.csv").toString());

    assertNull(dao.getCurrentPlayerId());
    dao.setCurrentPlayerId("alice");
    assertEquals("alice", dao.getCurrentPlayerId());
    dao.clearCurrentPlayerId();
    assertNull(dao.getCurrentPlayerId());
  }

  @Test
  void sessionIsNotSavedToTheFile(@TempDir Path dir) {
    final String file = dir.resolve("players.csv").toString();
    final FilePlayerDataAccessObject dao = new FilePlayerDataAccessObject(file);
    dao.save(new playerData("alice", "secret"));
    dao.setCurrentPlayerId("alice");

    assertNull(new FilePlayerDataAccessObject(file).getCurrentPlayerId());
  }

  @Test
  void blankLinesAreSkipped(@TempDir Path dir) throws IOException {
    final Path file = dir.resolve("players.csv");
    Files.write(file, List.of(HEADER, "alice,secret,3,1,0", "", "bob,pw,2,2,1", ""),
        StandardCharsets.UTF_8);

    final FilePlayerDataAccessObject dao = new FilePlayerDataAccessObject(file.toString());

    assertEquals(2, dao.getAllPlayers().size());
    assertEquals(2, dao.getPlayerData("bob").getGameWin());
  }

  @Test
  void oldFilesWithAnAchievementsColumnStillLoad(@TempDir Path dir) throws IOException {
    final Path file = dir.resolve("players.csv");
    Files.write(file, List.of(HEADER + ",achievements", "alice,secret,3,1,2,first_win"),
        StandardCharsets.UTF_8);

    final playerData alice = new FilePlayerDataAccessObject(file.toString()).getPlayerData("alice");

    assertEquals(3, alice.getGamesPlayed());
    assertEquals(1, alice.getGameWin());
    assertEquals(2, alice.getUnoCallsMade());
  }

  @Test
  void savingRewritesOldFilesInTheCurrentFormat(@TempDir Path dir) throws IOException {
    final Path file = dir.resolve("players.csv");
    Files.write(file, List.of(HEADER + ",achievements", "alice,secret,3,1,2,first_win"),
        StandardCharsets.UTF_8);
    final FilePlayerDataAccessObject dao = new FilePlayerDataAccessObject(file.toString());

    dao.save(new playerData("bob", "pw"));

    final List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
    assertEquals(HEADER, lines.get(0));
    assertEquals("alice,secret,3,1,2", lines.get(1));
    assertEquals("bob,pw,0,0,0", lines.get(2));
  }

  @Test
  void unexpectedHeaderIsRejected(@TempDir Path dir) throws IOException {
    final Path file = dir.resolve("players.csv");
    Files.write(file, List.of("name,pass", "alice,secret"), StandardCharsets.UTF_8);

    assertThrows(IllegalStateException.class,
        () -> new FilePlayerDataAccessObject(file.toString()));
  }

  @Test
  void lineWithWrongNumberOfColumnsIsRejected(@TempDir Path dir) throws IOException {
    final Path file = dir.resolve("players.csv");
    Files.write(file, List.of(HEADER, "alice,secret,3"), StandardCharsets.UTF_8);

    assertThrows(IllegalStateException.class,
        () -> new FilePlayerDataAccessObject(file.toString()));
  }
}
