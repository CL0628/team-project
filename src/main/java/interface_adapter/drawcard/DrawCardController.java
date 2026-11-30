package interface_adapter.drawcard;

import use_case.drawcard.DrawCardInputBoundary;
import use_case.drawcard.DrawCardInputData;

/**
 * Passes draw-card requests from the view to the use case.
 */
public class DrawCardController {

    private final DrawCardInputBoundary drawCardInteractor;

    /**
     * Creates the Draw Card controller.
     *
     * @param drawCardInteractor the use case that handles drawing
     */
    public DrawCardController(DrawCardInputBoundary drawCardInteractor) {
        this.drawCardInteractor = drawCardInteractor;
    }

    /**
     * Requests that the specified player draw one card.
     *
     * @param playerId the ID of the player requesting to draw
     */
    public void execute(String playerId) {
        final DrawCardInputData inputData = new DrawCardInputData(playerId);

        drawCardInteractor.execute(inputData);

    }
}
