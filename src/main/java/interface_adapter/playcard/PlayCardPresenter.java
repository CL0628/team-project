package interface_adapter.playcard;

import interface_adapter.ViewManagerModel;
import interface_adapter.ingame.InGameState;
import interface_adapter.ingame.InGameStateMapper;
import interface_adapter.ingame.InGameViewModel;
import use_case.playcard.PlayCardOutputBoundary;
import use_case.playcard.PlayCardOutputData;

import java.util.Objects;

/** Publishes play-card results to the in-game screen. */
public class PlayCardPresenter implements PlayCardOutputBoundary {

    private final InGameViewModel inGameViewModel;
    private final InGameStateMapper stateMapper;
    private final ViewManagerModel viewManagerModel;

    public PlayCardPresenter(ViewManagerModel viewManagerModel,
                             InGameViewModel inGameViewModel) {
        this.viewManagerModel = Objects.requireNonNull(viewManagerModel);
        this.inGameViewModel = Objects.requireNonNull(inGameViewModel);
        this.stateMapper = new InGameStateMapper();
    }

    @Override
    public void prepareSuccessView(PlayCardOutputData outputData) {
        final String message = outputData.getEffectMessage() == null
                ? "Card played." : outputData.getEffectMessage();
        inGameViewModel.setState(stateMapper.map(outputData.getInGameSnapshot(), message));
        inGameViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final InGameState state = inGameViewModel.getState();
        state.setStatusMessage(errorMessage == null ? "" : errorMessage);
        inGameViewModel.notifyStateChanged();
    }

    /**
     * Tells the ViewManagerModel to switch to the given screen.
     *
     * @param viewName the name of the screen to show
     */
    private void showView(String viewName) {
        viewManagerModel.setState(viewName);
        viewManagerModel.notifyViewChanged();
    }
}
