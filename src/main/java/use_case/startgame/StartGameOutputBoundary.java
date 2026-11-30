package use_case.startgame;

public interface StartGameOutputBoundary {
    /**
     * Called when the game started successfully
     *
     * @param outputData information for initializing a game
     */
    void prepareSuccessView(StartGameOutputData outputData);

    /**
     * Called when failed to start game.
     *
     * @param errorMessage why it failed, ready to show to the user
     */
    void prepareFailView(String errorMessage);
}