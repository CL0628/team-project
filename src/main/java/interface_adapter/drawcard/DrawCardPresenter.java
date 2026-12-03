package interface_adapter.drawcard;

import interface_adapter.ingame.InGameStateMapper;
import interface_adapter.ingame.InGameViewModel;
import use_case.drawcard.DrawCardOutputBoundary;
import use_case.drawcard.DrawCardOutputData;

/**
 * Presents draw-card results through the in-game view model.
 */
public class DrawCardPresenter implements DrawCardOutputBoundary {

    private final InGameViewModel inGameViewModel;
    private final InGameStateMapper stateMapper =
            new InGameStateMapper();

    /**
     * Creates the Draw Card presenter.
     *
     * @param inGameViewModel the view model to update
     */
    public DrawCardPresenter(InGameViewModel inGameViewModel) {
        this.inGameViewModel = inGameViewModel;
    }

    /**
     * Updates the table after a successful draw.
     *
     * @param outputData the drawn card and updated table state
     */

    @Override
    public void prepareSuccessView(DrawCardOutputData outputData) {
        inGameViewModel.setState(stateMapper.map(
                outputData.getInGameSnapshot(),
                "Card drawn."));

        inGameViewModel.notifyStateChanged();
    }

    /**
     * Displays an error without replacing the table state.
     *
     * @param errorMessage the reason the draw failed
     */
    @Override
    public void prepareFailView(String errorMessage) {
        inGameViewModel.getState().setStatusMessage(errorMessage);
        inGameViewModel.notifyStateChanged();
    }
}
