package interface_adapter.completegame;

import use_case.completegame.CompleteGameInputBoundary;

import java.util.Objects;

/**
 * Forwards requests to complete the current game.
 */
public final class CompleteGameController {

    private final CompleteGameInputBoundary inputBoundary;

    public CompleteGameController(
            CompleteGameInputBoundary inputBoundary) {
        this.inputBoundary = Objects.requireNonNull(inputBoundary);
    }

    public void execute() {
        inputBoundary.execute();
    }
}