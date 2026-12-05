package use_case.completegame;

/**
 * Defines how game completion results are presented.
 */
public interface CompleteGameOutputBoundary {

    /**
     * Presents a successfully saved game result.
     *
     * @param outputData the completed game's result
     */
    void prepareSuccessView(CompleteGameOutputData outputData);

    /**
     * Presents the reason game completion failed.
     *
     * @param message describes why the game could not be completed
     */
    void prepareFailView(String message);
}