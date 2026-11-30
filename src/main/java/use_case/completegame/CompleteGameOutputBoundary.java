package use_case.completegame;

/**
 * Defines how game completion results are presented.
 */
public interface CompleteGameOutputBoundary {

    void prepareSuccessView(CompleteGameOutputData outputData);

    void prepareFailView(String message);
}