package dataaccess;

import entity.LeaderboardEntry;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import usecase.leaderboard.LeaderboardDataAccessException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the LootLocker leaderboard against a fake HTTP transport, so no real
 * network requests are made.
 */
class LootLockerLeaderboardDataAccessObjectTest {

  private static final String BASE = "https://api.lootlocker.io/game";
  private static final String BOARD = BASE + "/leaderboards/wins";

  private final FakeTransport http = new FakeTransport();
  private final LootLockerLeaderboardDataAccessObject dao =
      new LootLockerLeaderboardDataAccessObject(http, "game-key", "wins");

  @AfterEach
  void clearInterruptFlag() {
    Thread.interrupted();
  }

  @Test
  void submitWinsSignsInRenamesAndPostsScore() throws LeaderboardDataAccessException {
    dao.submitWins("judy", 4);

    assertEquals(3, http.requests.size());

    final Request login = http.requests.get(0);
    assertEquals("POST", login.method);
    assertEquals(BASE + "/v2/session/guest", login.url);
    assertTrue(login.body.contains("game-key"));
    assertTrue(login.body.contains(LootLockerLeaderboardDataAccessObject.identifierFor("judy")));
    assertFalse(login.headers.containsKey("x-session-token"));

    final Request rename = http.requests.get(1);
    assertEquals("PATCH", rename.method);
    assertEquals(BASE + "/player/name", rename.url);
    assertTrue(rename.body.contains("\"judy\""));
    assertEquals("token-1", rename.headers.get("x-session-token"));

    final Request submit = http.requests.get(2);
    assertEquals("POST", submit.method);
    assertEquals(BOARD + "/submit", submit.url);
    assertTrue(submit.body.replace(" ", "").contains("\"score\":4"));
    assertEquals("token-1", submit.headers.get("x-session-token"));
  }

  @Test
  void everyRequestSendsApiVersionAndJsonHeaders() throws LeaderboardDataAccessException {
    dao.submitWins("judy", 1);

    for (Request request : http.requests) {
      assertEquals("application/json", request.headers.get("Content-Type"));
      assertEquals("2021-03-01", request.headers.get("LL-Version"));
    }
  }

  @Test
  void signInIsReusedForTheSamePlayer() throws LeaderboardDataAccessException {
    dao.submitWins("judy", 1);
    dao.submitWins("judy", 2);

    assertEquals(1, http.count("POST", BASE + "/v2/session/guest"));
    assertEquals(2, http.count("POST", BOARD + "/submit"));
  }

  @Test
  void differentPlayersGetDifferentSessions() throws LeaderboardDataAccessException {
    dao.submitWins("judy", 1);
    dao.submitWins("cathy", 1);

    assertEquals(2, http.count("POST", BASE + "/v2/session/guest"));
    assertEquals("token-2", http.requests.get(http.requests.size() - 1).headers.get("x-session-token"));
  }

  @Test
  void topEntriesAreReadWithoutRenamingTheReaderAccount() throws LeaderboardDataAccessException {
    http.listBody = "{\"items\":["
        + "{\"rank\":1,\"score\":3,\"player\":{\"name\":\"ab\"}},"
        + "{\"rank\":2,\"score\":2,\"player\":{\"name\":\"asdf\"}}]}";

    final List<LeaderboardEntry> top = dao.getTopEntries(9);

    assertEquals(2, top.size());
    assertEquals("ab", top.get(0).getPlayerId());
    assertEquals(1, top.get(0).getRank());
    assertEquals(3, top.get(0).getWins());
    assertEquals("asdf", top.get(1).getPlayerId());
    assertEquals(0, http.count("PATCH", BASE + "/player/name"));
    assertEquals(1, http.count("GET", BOARD + "/list?count=9"));
  }

  @Test
  void entriesWithoutARankAreSkippedAndMissingNamesBecomeGuest() throws LeaderboardDataAccessException {
    http.listBody = "{\"items\":["
        + "{\"rank\":0,\"score\":5,\"player\":{\"name\":\"unranked\"}},"
        + "{\"rank\":1,\"score\":2,\"player\":{\"name\":\"\"}},"
        + "{\"rank\":2,\"score\":1}]}";

    final List<LeaderboardEntry> top = dao.getTopEntries(9);

    assertEquals(2, top.size());
    assertEquals("Guest", top.get(0).getPlayerId());
    assertEquals("Guest", top.get(1).getPlayerId());
  }

  @Test
  void responseWithNoItemsGivesEmptyList() throws LeaderboardDataAccessException {
    http.listBody = "{}";
    assertTrue(dao.getTopEntries(9).isEmpty());
  }

  @Test
  void requestedCountIsKeptBetweenOneAndTwoThousand() throws LeaderboardDataAccessException {
    dao.getTopEntries(0);
    dao.getTopEntries(5000);

    assertEquals(1, http.count("GET", BOARD + "/list?count=1"));
    assertEquals(1, http.count("GET", BOARD + "/list?count=2000"));
  }

  @Test
  void entryForPlayerUsesTheirOwnUsername() throws LeaderboardDataAccessException {
    http.memberBody = "{\"rank\":5,\"score\":1,\"player\":{\"name\":\"stale-name\"}}";

    final LeaderboardEntry entry = dao.getEntryForPlayer("judy");

    assertEquals(5, entry.getRank());
    assertEquals(1, entry.getWins());
    assertEquals("judy", entry.getPlayerId());
    assertEquals(1, http.count("GET", BOARD + "/member/101"));
  }

  @Test
  void playerNotOnTheBoardReturnsNull() throws LeaderboardDataAccessException {
    http.memberStatus = 404;
    assertNull(dao.getEntryForPlayer("judy"));
  }

  @Test
  void playerWithRankZeroReturnsNull() throws LeaderboardDataAccessException {
    http.memberBody = "{\"rank\":0,\"score\":0}";
    assertNull(dao.getEntryForPlayer("judy"));
  }

  @Test
  void negativeScoreIsShownAsZero() throws LeaderboardDataAccessException {
    http.memberBody = "{\"rank\":3,\"score\":-2}";
    assertEquals(0, dao.getEntryForPlayer("judy").getWins());
  }

  @Test
  void httpErrorBecomesLeaderboardErrorWithStatusCode() {
    http.submitStatus = 500;

    final LeaderboardDataAccessException error =
        assertThrows(LeaderboardDataAccessException.class, () -> dao.submitWins("judy", 1));
    assertTrue(error.getMessage().contains("500"));
    assertTrue(error.getMessage().contains("submit wins"));
  }

  @Test
  void failedSignInStopsBeforeSubmitting() {
    http.loginStatus = 401;

    assertThrows(LeaderboardDataAccessException.class, () -> dao.submitWins("judy", 1));
    assertEquals(0, http.count("POST", BOARD + "/submit"));
  }

  @Test
  void failedSignInIsNotCachedSoTheNextTryRetries() {
    http.loginStatus = 401;
    assertThrows(LeaderboardDataAccessException.class, () -> dao.submitWins("judy", 1));

    http.loginStatus = 200;
    assertThrowsNothing(() -> dao.submitWins("judy", 1));
    assertEquals(2, http.count("POST", BASE + "/v2/session/guest"));
  }

  @Test
  void networkFailureBecomesLeaderboardError() {
    http.throwIo = true;

    final LeaderboardDataAccessException error =
        assertThrows(LeaderboardDataAccessException.class, () -> dao.getTopEntries(9));
    assertEquals("Couldn't reach LootLocker", error.getMessage());
  }

  @Test
  void interruptionBecomesLeaderboardErrorAndKeepsInterruptFlag() {
    http.throwInterrupted = true;

    assertThrows(LeaderboardDataAccessException.class, () -> dao.getTopEntries(9));
    assertTrue(Thread.currentThread().isInterrupted());
  }

  @Test
  void malformedResponsesBecomeLeaderboardErrors() {
    http.listBody = "not json";
    assertThrows(LeaderboardDataAccessException.class, () -> dao.getTopEntries(9));

    http.memberBody = "not json";
    assertThrows(LeaderboardDataAccessException.class, () -> dao.getEntryForPlayer("judy"));
  }

  @Test
  void signInResponseWithoutTokenBecomesLeaderboardError() {
    http.loginBodyOverride = "{\"player_id\":1}";
    assertThrows(LeaderboardDataAccessException.class, () -> dao.submitWins("judy", 1));
  }

  @Test
  void identifierIsStablePerUsernameAndDifferentBetweenUsernames() {
    assertEquals(LootLockerLeaderboardDataAccessObject.identifierFor("judy"),
        LootLockerLeaderboardDataAccessObject.identifierFor("judy"));
    assertNotEquals(LootLockerLeaderboardDataAccessObject.identifierFor("judy"),
        LootLockerLeaderboardDataAccessObject.identifierFor("Judy"));
  }

  @Test
  void leaderboardKeyIsUrlEncoded() throws LeaderboardDataAccessException {
    final LootLockerLeaderboardDataAccessObject spaced =
        new LootLockerLeaderboardDataAccessObject(http, "game-key", "most wins");

    spaced.getTopEntries(3);

    assertEquals(1, http.count("GET", BASE + "/leaderboards/most+wins/list?count=3"));
  }

  private static void assertThrowsNothing(ThrowingRunnable runnable) {
    try {
      runnable.run();
    }
    catch (Exception e) {
      throw new AssertionError("Expected no exception but got " + e, e);
    }
  }

  private interface ThrowingRunnable {
    void run() throws Exception;
  }

  private static final class Request {
    private final String method;
    private final String url;
    private final Map<String, String> headers;
    private final String body;

    Request(String method, String url, Map<String, String> headers, String body) {
      this.method = method;
      this.url = url;
      this.headers = new HashMap<>(headers);
      this.body = body == null ? "" : body;
    }
  }

  /** Pretends to be LootLocker. Each guest sign-in gets the next token and player id. */
  private static final class FakeTransport implements HttpTransport {
    private final List<Request> requests = new ArrayList<>();
    private int sessions;
    private int loginStatus = 200;
    private int submitStatus = 200;
    private int memberStatus = 200;
    private String loginBodyOverride;
    private String listBody = "{\"items\":[]}";
    private String memberBody = "{\"rank\":1,\"score\":1}";
    private boolean throwIo;
    private boolean throwInterrupted;

    @Override
    public Response send(String method, String url, Map<String, String> headers, String body)
        throws IOException, InterruptedException {
      requests.add(new Request(method, url, headers, body));
      if (throwIo) {
        throw new IOException("offline");
      }
      if (throwInterrupted) {
        throw new InterruptedException("stopped");
      }
      if (url.endsWith("/v2/session/guest")) {
        if (loginStatus != 200) {
          return new Response(loginStatus, "{\"error\":\"denied\"}");
        }
        if (loginBodyOverride != null) {
          return new Response(200, loginBodyOverride);
        }
        sessions++;
        return new Response(200, "{\"session_token\":\"token-" + sessions
            + "\",\"player_id\":" + (100 + sessions) + "}");
      }
      if (url.endsWith("/player/name")) {
        return new Response(200, "{}");
      }
      if (url.endsWith("/submit")) {
        return new Response(submitStatus, "{}");
      }
      if (url.contains("/list?count=")) {
        return new Response(200, listBody);
      }
      if (url.contains("/member/")) {
        return new Response(memberStatus, memberStatus == 200 ? memberBody : "{}");
      }
      return new Response(404, "unknown url " + url);
    }

    private int count(String method, String url) {
      int total = 0;
      for (Request request : requests) {
        if (request.method.equals(method) && request.url.equals(url)) {
          total++;
        }
      }
      return total;
    }
  }
}
