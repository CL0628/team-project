package interface_adapter.completegame;

import interface_adapter.ingame.InGameViewModel;
import interface_adapter.ingame.InGameViewModelListener;
import java.util.Objects;

/**
 * Requests completion once when a round enters the finished state.
 */
public final class CompleteGameTrigger
        implements InGameViewModelListener {
    /**
     * Provides the game display state checked by this listener.
     */

    private final InGameViewModel inGameViewModel;
    /**
     * Forwards game completion requests to the use case.
     */

    private final CompleteGameController controller;
    /**
     * Prevents repeated requests while the display state remains finished.
     */

    private boolean completionRequested;

    /**
     * Creates a listener that connects game state changes to completion.
     *
     * @param inGameViewModel supplies the current game display state
     * @param controller      handles requests to complete the current game
     * @throws NullPointerException if either argument is null
     */
    public CompleteGameTrigger(
            InGameViewModel inGameViewModel,
            CompleteGameController controller) {

        this.inGameViewModel = Objects.requireNonNull(inGameViewModel);
        this.controller = Objects.requireNonNull(controller);
    }

    /**
     * Requests completion on the first notification of a finished state.
     *
     * <p>A non-finished state resets the guard for the next round.
     */
    @Override
    public void stateChanged() {
        if (!inGameViewModel.getState().isGameFinished()) {
            completionRequested = false;
            return;
        }

        if (!completionRequested) {
            completionRequested = true;
            controller.execute();
        }
    }
}