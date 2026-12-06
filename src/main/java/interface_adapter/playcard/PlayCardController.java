package interface_adapter.playcard;

import entity.card.CardColor;
import usecase.playcard.PlayCardInputBoundary;
import usecase.playcard.PlayCardInputData;

/**
 * The controller for the Play Card Use Case.
 */
public class PlayCardController {

    private final PlayCardInputBoundary playCardUseCaseInteractor;

    /**
     * Controller constructor.
     *
     * @param playCardUseCaseInteractor use case interactor.
     */
    public PlayCardController(PlayCardInputBoundary playCardUseCaseInteractor) {
        this.playCardUseCaseInteractor = playCardUseCaseInteractor;
    }

    /**
     * Executes the Play Card Use Case.
     *
     * @param playerId player who's playing a card
     * @param selectedCardIndex index of the selected card from the player's hand
     * @param chosenColor chosen color if player plays a wild card
     */
    public void execute(String playerId, int selectedCardIndex, CardColor chosenColor) {
        final PlayCardInputData playCardInputData = new PlayCardInputData(playerId,
                selectedCardIndex, chosenColor);

        playCardUseCaseInteractor.execute(playCardInputData);

    }
}
