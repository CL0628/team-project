package use_case.drawcard;

/**
 * Input boundary for the Draw Card use case.
 */
public interface DrawCardInputBoundary {

    /**
     * Executes a request to draw one card.
     *
     * @param inputData the data identifying the player requesting to draw
     */
    void execute(DrawCardInputData inputData);
}
