package interface_adapter.completegame;

import interface_adapter.ViewManagerModel;
import use_case.completegame.CompleteGameOutputBoundary;
import use_case.completegame.CompleteGameOutputData;

import java.util.Objects;

/**
 * Formats completion results and requests the result screen.
 */
public final class CompleteGamePresenter
        implements CompleteGameOutputBoundary {

    private final ViewManagerModel viewManagerModel;
    private final CompleteGameViewModel viewModel;

    public CompleteGamePresenter(
            ViewManagerModel viewManagerModel,
            CompleteGameViewModel viewModel) {

        this.viewManagerModel = Objects.requireNonNull(viewManagerModel);
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    @Override
    public void prepareSuccessView(CompleteGameOutputData outputData) {
        String resultText = outputData.hasPlayerWon()
                ? "You won!"
                : "Game over";

        CompleteGameState state = new CompleteGameState(
                resultText,
                "Winner: " + outputData.getWinnerId(),
                "",
                true);

        viewModel.setState(state);
        showCompleteGameView();
    }

    @Override
    public void prepareFailView(String message) {
        CompleteGameState state = new CompleteGameState(
                "Unable to complete game",
                "",
                message,
                false);

        viewModel.setState(state);
        showCompleteGameView();
    }

    private void showCompleteGameView() {
        viewManagerModel.setState(CompleteGameViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}