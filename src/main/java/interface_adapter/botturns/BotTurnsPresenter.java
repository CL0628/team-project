package interface_adapter.botturns;

import interface_adapter.ingame.InGameStateMapper;
import interface_adapter.ingame.InGameViewModel;
import use_case.botturns.BotTurnsOutputBoundary;
import use_case.ingame.InGameSnapshot;

/**
 * Updates the table after a single bot turn.
 */
public class BotTurnsPresenter implements BotTurnsOutputBoundary {
    private final InGameViewModel viewModel;
    private final InGameStateMapper stateMapper =
            new InGameStateMapper();

    /**
     * Creates the bot turns presenter.
     *
     * @param viewModel the in-game view model to update
     */
    public BotTurnsPresenter(InGameViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(InGameSnapshot snapshot,
                                   String message) {
        viewModel.setState(stateMapper.map(snapshot, message));
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String message) {
        viewModel.getState().setStatusMessage(message);
        viewModel.notifyStateChanged();
    }
}
