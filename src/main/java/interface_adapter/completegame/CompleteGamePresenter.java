package interface_adapter.completegame;

import interface_adapter.ViewManagerModel;
import java.util.Objects;
import use_case.completegame.CompleteGameOutputBoundary;
import use_case.completegame.CompleteGameOutputData;

/**
 * Formats completion results and requests the result screen.
 */
public final class CompleteGamePresenter
        implements CompleteGameOutputBoundary {
    /**
     * Controls navigation to the game completion screen.
     */
    private final ViewManagerModel viewManagerModel;
    /**
     * Stores the display values for the game completion screen.
     */
    private final CompleteGameViewModel viewModel;

    /**
     * Creates the presenter with the application's shared view models.
     *
     * @param viewManagerModel controls screen navigation
     * @param viewModel        receives the completion display state
     * @throws NullPointerException if either argument is null
     */
    public CompleteGamePresenter(
            ViewManagerModel viewManagerModel,
            CompleteGameViewModel viewModel) {

        this.viewManagerModel = Objects.requireNonNull(viewManagerModel);
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    /**
     * Formats a saved result and displays the completion screen.
     *
     * @param outputData the successfully completed game's result
     * @throws NullPointerException if outputData is null
     */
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

    /**
     * Prepares an error state and displays the completion screen.
     *
     * @param message describes why the game could not be completed
     */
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

    /**
     * Shows the completion screen through the application's view manager.
     */
    private void showCompleteGameView() {
        viewManagerModel.setState(CompleteGameViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}