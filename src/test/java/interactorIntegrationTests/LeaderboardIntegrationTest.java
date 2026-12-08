package interactorIntegrationTests;

import dataaccess.FilePlayerDataAccessObject;
import dataaccess.HttpTransport;
import dataaccess.LocalLeaderboardDataAccessObject;
import dataaccess.LootLockerLeaderboardDataAccessObject;
import entity.playerData;
import interfaceadapter.leaderboard.LeaderboardController;
import interfaceadapter.leaderboard.LeaderboardPresenter;
import interfaceadapter.leaderboard.LeaderboardState;
import interfaceadapter.leaderboard.LeaderboardViewModel;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import usecase.leaderboard.LeaderboardDataAccessInterface;
import usecase.leaderboard.LeaderboardInteractor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs the leaderboard from controller to view model with real data access objects:
 * the offline players.csv leaderboard, and the LootLocker leaderboard talking to a
 * fake in-memory LootLocker server.
 */
class LeaderboardIntegrationTest {

  @Test
  void offlineLeaderboardShowsPodiumAndNumberedRows(@TempDir Path dir) {
    final FilePlayerDataAccessObject players = playersFile(dir);
    addPlayer(players, "ab", 3);
    addPlayer(players, "a", 2);
    addPlayer(players, "asdf", 2);
    addPlayer(players, "lica", 2);
    addPlayer(players, "Yunjie Zhu", 1);
    addPlayer(players, "newbie", 0);

    final LeaderboardState state = open(players, new LocalLeaderboardDataAccessObject(players::getAllPlayers));

    assertEquals(List.of("ab", "a", "asdf"), podiumNames(state));
    assertEquals("3 wins", state.getPodium().get(0).getWinsText());
    assertEquals(2, state.getRows().size());
    assertEquals("#4", state.getRows().get(0).getRankText());
    assertEquals("lica", state.getRows().get(0).getName());
    assertEquals("#5", state.getRows().get(1).getRankText());
    assertEquals("Yunjie Zhu", state.getRows().get(1).getName());
    assertNull(state.getYouRow(), "Nobody is logged in");
    assertNull(state.getMessage());
  }

  @Test
  void offlineLeaderboardHighlightsTheLoggedInPlayer(@TempDir Path dir) {
    final FilePlayerDataAccessObject players = playersFile(dir);
    addPlayer(players, "ab", 3);
    addPlayer(players, "a", 2);
    addPlayer(players, "asdf", 2);
    addPlayer(players, "lica", 2);
    players.setCurrentPlayerId("lica");

    final LeaderboardState state = open(players, new LocalLeaderboardDataAccessObject(players::getAllPlayers));

    assertTrue(state.getRows().get(0).isCurrentPlayer());
    assertNull(state.getYouRow(), "lica is already in the list");
  }

  @Test
  void offlinePlayerOutsideTopNineGetsAYouRow(@TempDir Path dir) {
    final FilePlayerDataAccessObject players = playersFile(dir);
    for (int i = 1; i <= 9; i++) {
      addPlayer(players, "p" + i, 20 - i);
    }
    addPlayer(players, "judy", 1);
    players.setCurrentPlayerId("judy");

    final LeaderboardState state = open(players, new LocalLeaderboardDataAccessObject(players::getAllPlayers));

    assertEquals(3, state.getPodium().size());
    assertEquals(6, state.getRows().size());
    assertEquals("#10", state.getYouRow().getRankText());
    assertEquals("You", state.getYouRow().getName());
  }

  @Test
  void offlinePlayerWithNoWinsIsShownAsUnranked(@TempDir Path dir) {
    final FilePlayerDataAccessObject players = playersFile(dir);
    addPlayer(players, "ab", 3);
    addPlayer(players, "judy", 0);
    players.setCurrentPlayerId("judy");

    final LeaderboardState state = open(players, new LocalLeaderboardDataAccessObject(players::getAllPlayers));

    assertEquals("–", state.getYouRow().getRankText());
    assertEquals("0", state.getYouRow().getWinsText());
  }

  @Test
  void emptyOfflineLeaderboardShowsEmptyMessage(@TempDir Path dir) {
    final FilePlayerDataAccessObject players = playersFile(dir);
    addPlayer(players, "newbie", 0);

    final LeaderboardState state = open(players, new LocalLeaderboardDataAccessObject(players::getAllPlayers));

    assertEquals("No wins yet. Be the first!", state.getMessage());
  }

  @Test
  void lootLockerReceivesLocalWinsAndShowsThemOnTheBoard(@TempDir Path dir) {
    final FakeLootLockerServer server = new FakeLootLockerServer();
    server.existingScore("ab", 3);
    server.existingScore("asdf", 2);
    final FilePlayerDataAccessObject players = playersFile(dir);
    addPlayer(players, "judy", 5);
    players.setCurrentPlayerId("judy");

    final LeaderboardState state = open(players,
        new LootLockerLeaderboardDataAccessObject(server, "game-key", "wins"));

    assertEquals(5, server.scoreOf("judy"), "Opening the leaderboard should upload local wins");
    assertEquals(List.of("judy", "ab", "asdf"), podiumNames(state));
    assertEquals("5 wins", state.getPodium().get(0).getWinsText());
    assertNull(state.getYouRow());
  }

  @Test
  void lootLockerScoreIsReplacedNotAddedWhenOpenedAgain(@TempDir Path dir) {
    final FakeLootLockerServer server = new FakeLootLockerServer();
    final FilePlayerDataAccessObject players = playersFile(dir);
    final playerData judy = addPlayer(players, "judy", 2);
    players.setCurrentPlayerId("judy");
    final LootLockerLeaderboardDataAccessObject lootLocker =
        new LootLockerLeaderboardDataAccessObject(server, "game-key", "wins");

    open(players, lootLocker);
    judy.setGameWin(3);
    players.save(judy);
    open(players, lootLocker);

    assertEquals(3, server.scoreOf("judy"));
  }

  @Test
  void lootLockerOutageShowsErrorMessage(@TempDir Path dir) {
    final FakeLootLockerServer server = new FakeLootLockerServer();
    server.down = true;
    final FilePlayerDataAccessObject players = playersFile(dir);

    final LeaderboardState state = open(players,
        new LootLockerLeaderboardDataAccessObject(server, "game-key", "wins"));

    assertEquals("Couldn't load the leaderboard. Try again later.", state.getMessage());
    assertTrue(state.getPodium().isEmpty());
  }

  private static LeaderboardState open(FilePlayerDataAccessObject players,
                                       LeaderboardDataAccessInterface leaderboard) {
    final LeaderboardViewModel viewModel = new LeaderboardViewModel();
    final LeaderboardInteractor interactor = new LeaderboardInteractor(
        leaderboard, players, players, new LeaderboardPresenter(viewModel));
    new LeaderboardController(interactor, Runnable::run).execute();
    return viewModel.getState();
  }

  private static FilePlayerDataAccessObject playersFile(Path dir) {
    return new FilePlayerDataAccessObject(dir.resolve("players.csv").toString());
  }

  private static playerData addPlayer(FilePlayerDataAccessObject players, String id, int wins) {
    final playerData player = new playerData(id, "pw");
    player.setGameWin(wins);
    player.setGamesPlayed(wins);
    players.save(player);
    return player;
  }

  private static List<String> podiumNames(LeaderboardState state) {
    final List<String> names = new ArrayList<>();
    for (LeaderboardState.PodiumSlot slot : state.getPodium()) {
      names.add(slot.getName());
    }
    return names;
  }

  /**
   * A tiny stand-in for the LootLocker API: guest sign-in, set name,
   * submit score (replaces the old one), list, and member lookup.
   */
  private static final class FakeLootLockerServer implements HttpTransport {
    private static final Pattern IDENTIFIER = Pattern.compile("\"player_identifier\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern NAME = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]*)\"");
    private static final Pattern SCORE = Pattern.compile("\"score\"\\s*:\\s*(-?\\d+)");

    private final Map<String, Integer> playerIdByIdentifier = new HashMap<>();
    private final Map<String, Integer> playerIdByToken = new HashMap<>();
    private final Map<Integer, String> names = new HashMap<>();
    private final Map<Integer, Integer> scores = new HashMap<>();
    private boolean down;
    private int nextId = 1;

    void existingScore(String name, int score) {
      final int id = nextId++;
      names.put(id, name);
      scores.put(id, score);
    }

    int scoreOf(String name) {
      for (Map.Entry<Integer, String> entry : names.entrySet()) {
        if (entry.getValue().equals(name)) {
          return scores.getOrDefault(entry.getKey(), 0);
        }
      }
      return -1;
    }

    @Override
    public Response send(String method, String url, Map<String, String> headers, String body) {
      if (down) {
        return new Response(503, "maintenance");
      }
      if (url.endsWith("/v2/session/guest")) {
        final String identifier = find(IDENTIFIER, body);
        final int id = playerIdByIdentifier.computeIfAbsent(identifier, key -> nextId++);
        final String token = "token-" + id;
        playerIdByToken.put(token, id);
        return new Response(200, "{\"session_token\":\"" + token + "\",\"player_id\":" + id + "}");
      }
      final Integer caller = playerIdByToken.get(headers.get("x-session-token"));
      if (caller == null) {
        return new Response(401, "no session");
      }
      if (url.endsWith("/player/name")) {
        names.put(caller, find(NAME, body));
        return new Response(200, "{}");
      }
      if (url.endsWith("/submit")) {
        scores.put(caller, Integer.parseInt(find(SCORE, body)));
        return new Response(200, "{}");
      }
      final List<Integer> ranked = ranked();
      if (url.contains("/list?count=")) {
        final int count = Integer.parseInt(url.substring(url.indexOf('=') + 1));
        final StringBuilder items = new StringBuilder();
        for (int i = 0; i < Math.min(count, ranked.size()); i++) {
          if (i > 0) {
            items.append(',');
          }
          final int id = ranked.get(i);
          items.append("{\"rank\":").append(i + 1)
              .append(",\"score\":").append(scores.get(id))
              .append(",\"player\":{\"name\":\"").append(names.getOrDefault(id, ""))
              .append("\"}}");
        }
        return new Response(200, "{\"items\":[" + items + "]}");
      }
      if (url.contains("/member/")) {
        final int id = Integer.parseInt(url.substring(url.lastIndexOf('/') + 1));
        final int index = ranked.indexOf(id);
        if (index < 0) {
          return new Response(404, "{}");
        }
        return new Response(200, "{\"rank\":" + (index + 1) + ",\"score\":" + scores.get(id) + "}");
      }
      return new Response(404, "unknown url");
    }

    private List<Integer> ranked() {
      final List<Integer> ids = new ArrayList<>(scores.keySet());
      ids.sort((first, second) -> Integer.compare(scores.get(second), scores.get(first)));
      return ids;
    }

    private static String find(Pattern pattern, String body) {
      final Matcher matcher = pattern.matcher(body);
      if (!matcher.find()) {
        throw new IllegalArgumentException("Missing field in " + body);
      }
      return matcher.group(1);
    }
  }
}
