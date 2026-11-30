package use_case.drawcard;

/**
 * Output boundary for the Draw Card use case.
 */
public interface DrawCardOutputBoundary {

    /**
     * Presents the result of a successful draw.
     *
     * @param outputData the drawn card and updated table state
     */
    void prepareSuccessView(DrawCardOutputData outputData);

    /**
     * Presents an error when the draw cannot be completed.
     *
     * @param errorMessage the reason the draw failed
     */
    void prepareFailView(String errorMessage);
}
