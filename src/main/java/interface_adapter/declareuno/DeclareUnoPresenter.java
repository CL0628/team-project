package interface_adapter.declareuno;

import interface_adapter.ingame.InGameStateMapper;
import interface_adapter.ingame.InGameViewModel;
import use_case.declareUno.DeclareUnoOutputBoundary;
import use_case.declareUno.DeclareUnoOutputData;

/**
 * Presents the result of declaring UNO.
 */
public class DeclareUnoPresenter implements DeclareUnoOutputBoundary {

    private final InGameViewModel inGameViewModel;
    private final InGameStateMapper stateMapper = new InGameStateMapper();

    /**
     * Creates the Declare UNO presenter.
     *
     * @param inGameViewModel the view model to update
     */
    public DeclareUnoPresenter(InGameViewModel inGameViewModel) {
        this.inGameViewModel = inGameViewModel;
    }

    @Override
    public void prepareSuccessView(DeclareUnoOutputData outputData) {
        inGameViewModel.setState(
                stateMapper.map(
                        outputData.getInGameSnapshot(),
                        "UNO declared!"));
        inGameViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        inGameViewModel.getState().setStatusMessage(errorMessage);
        inGameViewModel.notifyStateChanged();
    }

    @Override
    public void prepareTimeoutView(DeclareUnoOutputData outputData) {
        inGameViewModel.setState(
                stateMapper.map(
                        outputData.getInGameSnapshot(),
                        "UNO missed! You drew two penalty cards."));
        inGameViewModel.notifyStateChanged();
    }
}
