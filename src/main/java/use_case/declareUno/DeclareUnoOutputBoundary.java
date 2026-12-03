package use_case.declareUno;

/**
 * The output boundary for declaring UNO.
 */
public interface DeclareUnoOutputBoundary {

    /**
     * Presents a successful UNO declaration.
     *
     * @param outputData the updated game state
     */
    void prepareSuccessView(DeclareUnoOutputData outputData);

    /**
     * Presents a failed UNO declaration.
     *
     * @param errorMessage the reason the declaration failed
     */
    void prepareFailView(String errorMessage);

    /**
     * Presents the result of a missed UNO declaration.
     *
     * @param outputData the game state after the penalty
     */
    void prepareTimeoutView(DeclareUnoOutputData outputData);
}
