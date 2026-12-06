package usecase.playcard;

/**
 * The Output Boundary of Play Card Use Case.
 */
public interface PlayCardOutputBoundary {

    /**
     * Prepares the success view for the Play Card Use Case.
     *
     * @param outputData the output data
     */
    void prepareSuccessView(PlayCardOutputData outputData);

    /**
     * Prepares the failure view for the Play Card Use Case.
     *
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
