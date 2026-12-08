package dataaccess;

import entity.playerData;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class FilePlayerDataAccessObjectTest {
    @Test
    void reloadsUpdatedStatsFromCsv(@TempDir Path directory) {
        final String file = directory.resolve("players.csv").toString();
        final FilePlayerDataAccessObject dao = new FilePlayerDataAccessObject(file);
        final playerData player = new playerData("alice", "test-password");
        player.setGamesPlayed(10);
        player.setGameWin(4);
        player.setUnoCallsMade(3);
        dao.save(player);

        player.setGamesPlayed(11);
        player.setGameWin(5);
        dao.save(player);

        final FilePlayerDataAccessObject reopened = new FilePlayerDataAccessObject(file);
        final playerData loaded = reopened.getPlayerData("alice");
        assertNotNull(loaded);
        assertEquals(11, loaded.getGamesPlayed());
        assertEquals(5, loaded.getGameWin());
        assertEquals(3, loaded.getUnoCallsMade());
        assertEquals(1, reopened.getAllPlayers().size(), "Updating stats must not duplicate the account");
    }
}
