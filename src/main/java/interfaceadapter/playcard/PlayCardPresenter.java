package interfaceadapter.playcard;

import interfaceadapter.ViewManagerModel;
import interfaceadapter.ingame.InGameState;
import interfaceadapter.ingame.InGameStateMapper;
import interfaceadapter.ingame.InGameViewModel;
import java.util.Objects;
import usecase.playcard.PlayCardOutputBoundary;
import usecase.playcard.PlayCardOutputData;

/** Publishes play-card results to the in-game screen. */
public class PlayCardPresenter implements PlayCardOutputBoundary {

    private final InGameViewModel inGameViewModel;
    private final InGameStateMapper stateMapper;
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates a presenter that updates the in-game screen.
     *
     * @param viewManagerModel the model that controls which screen is shown; must not be null
     * @param inGameViewModel  the view model for the in-game screen; must not be null
     * @throws NullPointerException if either argument is null
     */
    public PlayCardPresenter(ViewManagerModel viewManagerModel,
                             InGameViewModel inGameViewModel) {
        this.viewManagerModel = Objects.requireNonNull(viewManagerModel);
        this.inGameViewModel = Objects.requireNonNull(inGameViewModel);
        this.stateMapper = new InGameStateMapper();
    }

    /**
     * Updates the in-game screen after a card is played, showing the card's effect message,
     * or "Card played." if there is none.
     *
     * @param outputData the result of playing the card
     */
    @Override
    public void prepareSuccessView(PlayCardOutputData outputData) {
        final String message = outputData.getEffectMessage() == null
                ? "Card played." : outputData.getEffectMessage();
        inGameViewModel.setState(stateMapper.map(outputData.getInGameSnapshot(), message));
        inGameViewModel.notifyStateChanged();
    }

    /**
     * Shows why the card could not be played, keeping the rest of the screen as it was.
     *
     * @param errorMessage the reason the play failed, or null for no message
     */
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