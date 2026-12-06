package usecase.startgame;

import java.util.Objects;
import usecase.ingame.InGameSnapshot;

/**
 * Output data produced after a new game has been initialized.
 */
public final class StartGameOutputData {
    private final InGameSnapshot inGameSnapshot;

    /**
     * The constructor.
     *
     * @param inGameSnapshot the final in-game-snapshot produced at the end of a game.
     */
    public StartGameOutputData(InGameSnapshot inGameSnapshot) {
        this.inGameSnapshot = Objects.requireNonNull(
                inGameSnapshot, "inGameSnapshot must not be null");
    }

    public InGameSnapshot getInGameSnapshot() {
        return inGameSnapshot;
    }
}