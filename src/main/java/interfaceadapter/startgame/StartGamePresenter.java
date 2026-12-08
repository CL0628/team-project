package interfaceadapter.startgame;

import interfaceadapter.ViewManagerModel;
import interfaceadapter.ingame.InGameState;
import interfaceadapter.ingame.InGameStateMapper;
import interfaceadapter.ingame.InGameViewModel;
import java.util.Objects;
import usecase.startgame.StartGameOutputBoundary;
import usecase.startgame.StartGameOutputData;

/** Publishes the initialized game table and then opens the in-game screen. */
public class StartGamePresenter implements StartGameOutputBoundary {

    private final ViewManagerModel viewManagerModel;
    private final InGameViewModel inGameViewModel;
    private final InGameStateMapper stateMapper;

    /**
     * Constructor of the Presenter.
     *
     * @param viewManagerModel a View Manager Model
     * @param inGameViewModel an In Game View Model
     */
    public StartGamePresenter(ViewManagerModel viewManagerModel,
                              InGameViewModel inGameViewModel) {
        this.viewManagerModel = Objects.requireNonNull(viewManagerModel);
        this.inGameViewModel = Objects.requireNonNull(inGameViewModel);
        this.stateMapper = new InGameStateMapper();
    }

    @Override
    public void prepareSuccessView(StartGameOutputData outputData) {
        // Maps the initialized InGameSnapshot into InGameState.
        InGameState initGameState = stateMapper.map(
                outputData.getInGameSnapshot(), "Game started!");
        inGameViewModel.setState(initGameState);
        inGameViewModel.notifyStateChanged();

        // Switches to InGameView.
        viewManagerModel.setState(InGameViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final InGameState state = inGameViewModel.getState();
        state.setStatusMessage(errorMessage == null ? "" : errorMessage);
        inGameViewModel.notifyStateChanged();
    }
}
