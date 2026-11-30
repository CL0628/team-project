package interface_adapter.completegame;

import interface_adapter.ingame.InGameViewModel;
import interface_adapter.ingame.InGameViewModelListener;

import java.util.Objects;

/**
 * Requests completion once when a round enters the finished state.
 */
public final class CompleteGameTrigger
        implements InGameViewModelListener {

    private final InGameViewModel inGameViewModel;
    private final CompleteGameController controller;
    private boolean completionRequested;

    public CompleteGameTrigger(
            InGameViewModel inGameViewModel,
            CompleteGameController controller) {

        this.inGameViewModel = Objects.requireNonNull(inGameViewModel);
        this.controller = Objects.requireNonNull(controller);
    }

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