package dataaccess;

import entity.LeaderboardEntry;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import usecase.leaderboard.LeaderboardDataAccessException;
import usecase.leaderboard.LeaderboardDataAccessInterface;

/**
 * Keeps the wins leaderboard on LootLocker (Game API), so every copy of the game shares it.
 *
 * <p>Each local account is matched to one LootLocker guest player. The guest's identifier
 * is made from the username, so the same username always gets the same LootLocker player,
 * and the LootLocker player's name is set to the username so it shows on the board.
 *
 * <p>LootLocker setup: create a <b>player</b> leaderboard whose key matches leaderboardKey,
 * and turn on score submission from the Game API for it.
 */
public class LootLockerLeaderboardDataAccessObject implements LeaderboardDataAccessInterface {

    private static final String BASE_URL = "https://api.lootlocker.io/game";
    private static final String API_VERSION = "2021-03-01";
    private static final String GAME_VERSION = "1.0.0";
    private static final String IDENTIFIER_PREFIX = "uno-desktop:";
    /** A shared guest account used only to read the leaderboard. */
    private static final String READER_ACCOUNT = "__leaderboard_reader__";
    private static final int MAX_COUNT = 2000;

    private final HttpTransport http;
    private final String gameKey;
    private final String leaderboardKey;
    private final Map<String, Session> sessions = new HashMap<>();

    /**
     * Creates the DAO.
     *
     * @param http           how to send requests (HttpTransport.javaHttpClient() in the app)
     * @param gameKey        the game API key from the LootLocker console
     * @param leaderboardKey the key of the wins leaderboard in the LootLocker console
     */
    public LootLockerLeaderboardDataAccessObject(HttpTransport http, String gameKey,
                                                 String leaderboardKey) {
        this.http = http;
        this.gameKey = gameKey;
        this.leaderboardKey = leaderboardKey;
    }

    @Override
    public void submitWins(String playerId, int wins) throws LeaderboardDataAccessException {
        final Session session = sessionFor(playerId);
        final JSONObject body = new JSONObject().put("score", wins);
        final HttpTransport.Response response = send("POST",
                leaderboardUrl() + "/submit", session.token, body.toString());
        requireSuccess(response, "submit wins");
    }

    @Override
    public List<LeaderboardEntry> getTopEntries(int count) throws LeaderboardDataAccessException {
        final int safeCount = Math.min(Math.max(1, count), MAX_COUNT);
        final Session reader = sessionFor(READER_ACCOUNT);
        final HttpTransport.Response response = send("GET",
                leaderboardUrl() + "/list?count=" + safeCount, reader.token, null);
        requireSuccess(response, "load the leaderboard");

        try {
            final JSONArray items = new JSONObject(response.getBody()).optJSONArray("items");
            final List<LeaderboardEntry> entries = new ArrayList<>();
            if (items != null) {
                for (int i = 0; i < items.length(); i++) {
                    final LeaderboardEntry entry = toEntry(items.getJSONObject(i), null);
                    if (entry != null) {
                        entries.add(entry);
                    }
                }
            }
            return entries;
        } catch (JSONException e) {
            throw new LeaderboardDataAccessException(
                    "Unexpected leaderboard response from LootLocker", e);
        }
    }

    @Override
    public LeaderboardEntry getEntryForPlayer(String playerId)
            throws LeaderboardDataAccessException {
        final Session session = sessionFor(playerId);
        final String url = leaderboardUrl() + "/member/" + encode(session.lootLockerPlayerId);
        final HttpTransport.Response response = send("GET", url, session.token, null);
        if (response.getStatusCode() == 404) {
            return null;
        }
        requireSuccess(response, "load your rank");

        try {
            return toEntry(new JSONObject(response.getBody()), playerId);
        } catch (JSONException e) {
            throw new LeaderboardDataAccessException(
                    "Unexpected member response from LootLocker", e);
        }
    }

    /**
     * Turns a LootLocker leaderboard item into an entry. Players without a score come back
     * with rank 0, so those count as "not ranked".
     */
    private static LeaderboardEntry toEntry(JSONObject json, String knownUsername) {
        final int rank = json.optInt("rank", 0);
        if (rank < 1) {
            return null;
        }
        String name = knownUsername;
        if (name == null) {
            final JSONObject player = json.optJSONObject("player");
            name = player == null ? "" : player.optString("name", "");
        }
        if (name == null || name.isBlank()) {
            name = "Guest";
        }
        return new LeaderboardEntry(rank, name, Math.max(0, json.optInt("score", 0)));
    }

    /** Signs a username in as its LootLocker guest player (once per run) and sets its name. */
    private synchronized Session sessionFor(String username)
            throws LeaderboardDataAccessException {
        final Session cached = sessions.get(username);
        if (cached != null) {
            return cached;
        }

        final JSONObject loginBody = new JSONObject()
                .put("game_key", gameKey)
                .put("game_version", GAME_VERSION)
                .put("player_identifier", identifierFor(username));
        final HttpTransport.Response login = send("POST",
                BASE_URL + "/v2/session/guest", null, loginBody.toString());
        requireSuccess(login, "sign in to LootLocker");

        final Session session;
        try {
            final JSONObject json = new JSONObject(login.getBody());
            final String token = json.getString("session_token");
            final String lootLockerPlayerId = String.valueOf(json.getInt("player_id"));
            session = new Session(token, lootLockerPlayerId);
        } catch (JSONException e) {
            throw new LeaderboardDataAccessException(
                    "Unexpected sign-in response from LootLocker", e);
        }

        if (!READER_ACCOUNT.equals(username)) {
            final JSONObject nameBody = new JSONObject().put("name", username);
            final HttpTransport.Response rename = send("PATCH",
                    BASE_URL + "/player/name", session.token, nameBody.toString());
            requireSuccess(rename, "set your player name");
        }

        sessions.put(username, session);
        return session;
    }

    /**
     * The same username always gives the same identifier, so it maps to the same
     * LootLocker player.
     */
    static String identifierFor(String username) {
        final byte[] bytes = (IDENTIFIER_PREFIX + username).getBytes(StandardCharsets.UTF_8);
        return UUID.nameUUIDFromBytes(bytes).toString();
    }

    private HttpTransport.Response send(String method, String url, String token, String body)
            throws LeaderboardDataAccessException {
        final Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("LL-Version", API_VERSION);
        if (token != null) {
            headers.put("x-session-token", token);
        }
        try {
            return http.send(method, url, headers, body);
        } catch (IOException e) {
            throw new LeaderboardDataAccessException("Couldn't reach LootLocker", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new LeaderboardDataAccessException("LootLocker request was interrupted", e);
        }
    }

    private static void requireSuccess(HttpTransport.Response response, String action)
            throws LeaderboardDataAccessException {
        if (!response.isSuccess()) {
            throw new LeaderboardDataAccessException("Couldn't " + action
                    + ": LootLocker returned HTTP " + response.getStatusCode()
                    + " " + response.getBody());
        }
    }

    private String leaderboardUrl() {
        return BASE_URL + "/leaderboards/" + encode(leaderboardKey);
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    /** A signed-in LootLocker guest player. */
    private static final class Session {
        private final String token;
        private final String lootLockerPlayerId;

        Session(String token, String lootLockerPlayerId) {
            this.token = token;
            this.lootLockerPlayerId = lootLockerPlayerId;
        }
    }
}