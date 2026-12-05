package interface_adapter.completegame;

/**
 * Contains the display values for the game completion screen.
 */
public final class CompleteGameState {
    /**
     * Contains the result heading, such as "You won!".
     */

    private final String resultText;
    /**
     * Contains the winner description, or an empty string if unavailable.
     */

    private final String winnerText;
    /**
     * Contains an error message, or an empty string when no error exists.
     */

    private final String errorMessage;
    /**
     * Indicates whether the game result was successfully saved.
     */

    private final boolean resultSaved;

    /**
     * Creates the default completion display state.
     */
    public CompleteGameState() {
        this("Game result", "", "", false);
    }

    /**
     * Creates a completion display state with the supplied values.
     *
     * @param resultText   the heading shown on the completion screen
     * @param winnerText   the winner description, or an empty string
     * @param errorMessage the error description, or an empty string
     * @param resultSaved  whether the result has been saved successfully
     */
    public CompleteGameState(
            String resultText,
            String winnerText,
            String errorMessage,
            boolean resultSaved) {

        this.resultText = resultText;
        this.winnerText = winnerText;
        this.errorMessage = errorMessage;
        this.resultSaved = resultSaved;
    }

    public String getResultText() {
        return resultText;
    }

    public String getWinnerText() {
        return winnerText;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isResultSaved() {
        return resultSaved;
    }
}