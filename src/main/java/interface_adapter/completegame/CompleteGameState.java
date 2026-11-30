package interface_adapter.completegame;

/**
 * Contains display values for the game completion screen.
 */
public final class CompleteGameState {

    private final String resultText;
    private final String winnerText;
    private final String errorMessage;
    private final boolean resultSaved;

    public CompleteGameState() {
        this("Game result", "", "", false);
    }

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