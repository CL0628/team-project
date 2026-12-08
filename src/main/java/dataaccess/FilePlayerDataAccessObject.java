package dataaccess;

import entity.PlayerData;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import usecase.completegame.CompleteGamePlayerDataAccessInterface;
import usecase.completegame.CompleteGameSessionInterface;
import usecase.leaderboard.LeaderboardPlayerDataAccessInterface;
import usecase.leaderboard.LeaderboardSessionInterface;
import usecase.login.LoginDataAccessInterface;
import usecase.logout.LogoutSessionInterface;
import usecase.signup.SignupDataAccessInterface;
import usecase.viewplayerstats.ViewPlayerStatsDataAccessInterface;
import usecase.viewplayerstats.ViewPlayerStatsSessionInterface;

/**
 * DAO for player data implemented using a CSV file to persist the data.
 *
 * <p>Each line is one player: username, password, games played, games won and UNO calls made.
 * Text values are URL-encoded so that commas or line breaks inside a value can't break the file.
 * Files saved by older versions, which had an extra achievements column, are still read; that
 * column is ignored and dropped the next time the file is saved.</p>
 */
public class FilePlayerDataAccessObject implements LoginDataAccessInterface,
        SignupDataAccessInterface,
        ViewPlayerStatsDataAccessInterface,
        ViewPlayerStatsSessionInterface,
        LeaderboardPlayerDataAccessInterface,
        LeaderboardSessionInterface,
        LogoutSessionInterface,
        CompleteGamePlayerDataAccessInterface,
        CompleteGameSessionInterface {

    private static final String HEADER =
            "username,password,games_played,game_win,uno_calls_made";
    private static final int COLUMNS = 5;
    /** The header written by older versions, which also saved achievements. */
    private static final String LEGACY_HEADER = HEADER + ",achievements";

    private final File csvFile;
    private final Map<String, PlayerData> players = new LinkedHashMap<>();
    private String currentPlayerId;

    /**
     * Creates the DAO, loading any players already saved in the file.
     * If the file doesn't exist yet, it is created.
     *
     * @param csvPath path to the CSV file, e.g. "players.csv"
     * @throws IllegalStateException if the file exists but can't be read
     */
    public FilePlayerDataAccessObject(String csvPath) {
        this.csvFile = new File(csvPath);
        if (csvFile.exists() && csvFile.length() > 0) {
            load();
        } else {
            writeFile();
        }
    }

    private void load() {
        try (BufferedReader reader =
                 Files.newBufferedReader(csvFile.toPath(), StandardCharsets.UTF_8)) {
            final String header = reader.readLine();
            final int columns;
            if (HEADER.equals(header)) {
                columns = COLUMNS;
            } else if (LEGACY_HEADER.equals(header)) {
                columns = COLUMNS + 1;
            } else {
                throw new IllegalStateException("Unexpected header in " + csvFile + ": " + header);
            }
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    final PlayerData player = parse(line, columns);
                    players.put(player.getId(), player);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + csvFile, e);
        }
    }

    private static PlayerData parse(String line, int columns) {
        final String[] col = line.split(",", -1);
        if (col.length != columns) {
            throw new IllegalStateException("Bad line in player file: " + line);
        }
        final PlayerData player = new PlayerData(decode(col[0]), decode(col[1]));
        player.setGamesPlayed(Integer.parseInt(col[2]));
        player.setGameWin(Integer.parseInt(col[3]));
        player.setUnoCallsMade(Integer.parseInt(col[4]));
        return player;
    }

    private static String format(PlayerData player) {
        return String.join(",",
            encode(player.getId()),
            encode(player.getPassword()),
            String.valueOf(player.getGamesPlayed()),
            String.valueOf(player.getGameWin()),
            String.valueOf(player.getUnoCallsMade()));
    }

    private void writeFile() {
        try (BufferedWriter writer =
                 Files.newBufferedWriter(csvFile.toPath(), StandardCharsets.UTF_8)) {
            writer.write(HEADER);
            writer.newLine();
            for (PlayerData player : players.values()) {
                writer.write(format(player));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not write " + csvFile, e);
        }
    }

    private static String encode(String text) {
        return URLEncoder.encode(text, StandardCharsets.UTF_8);
    }

    private static String decode(String text) {
        return URLDecoder.decode(text, StandardCharsets.UTF_8);
    }

    /**
     * Checks whether an account with this username exists.
     *
     * @param username the username to look for
     * @return true if the account exists
     */
    @Override
    public boolean existsById(String username) {
        return players.containsKey(username);
    }

    /**
     * Saves (or updates) a player and writes every player to the file.
     *
     * @param player the account to save
     */
    @Override
    public void save(PlayerData player) {
        players.put(player.getId(), player);
        writeFile();
    }

    @Override
    public PlayerData getPlayerData(String username) {
        return players.get(username);
    }

    /**
     * Returns every saved player, in the order they appear in the file.
     *
     * @return all players
     */
    public List<PlayerData> getAllPlayers() {
        return new ArrayList<>(players.values());
    }

    @Override
    public void setCurrentPlayerId(String username) {
        this.currentPlayerId = username;
    }

    @Override
    public String getCurrentPlayerId() {
        return currentPlayerId;
    }

    /**
     * Clears the current login identity while retaining saved player data.
     */
    @Override
    public void clearCurrentPlayerId() {
        currentPlayerId = null;
    }
}
