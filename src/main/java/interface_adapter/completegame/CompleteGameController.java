package interface_adapter.completegame;

import java.util.Objects;
import use_case.completegame.CompleteGameInputBoundary;


/**
 * Forwards requests to complete the current game.
 */
public final class CompleteGameController {
    /**
     * Handles requests to record and present the current game's result.
     */
    private final CompleteGameInputBoundary inputBoundary;

    /**
     * Creates the controller with the game completion input boundary.
     *
     * @param inputBoundary handles the game completion use case
     * @throws NullPointerException if inputBoundary is null
     */
    public CompleteGameController(
            CompleteGameInputBoundary inputBoundary) {
        this.inputBoundary = Objects.requireNonNull(inputBoundary);
    }

    /**
     * Requests completion of the current game.
     */
    public void execute() {
        inputBoundary.execute();
    }
}