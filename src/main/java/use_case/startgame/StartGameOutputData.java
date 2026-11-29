package use_case.startgame;

import use_case.ingame.InGameSnapshot;

import java.util.Objects;

/**
 * Output data produced after a new game has been initialized.
 */
public final class StartGameOutputData {
    private final InGameSnapshot inGameSnapshot;

    public StartGameOutputData(InGameSnapshot inGameSnapshot) {
        this.inGameSnapshot = Objects.requireNonNull(
                inGameSnapshot, "inGameSnapshot must not be null");
    }

    public InGameSnapshot getInGameSnapshot() {
        return inGameSnapshot;
    }
}