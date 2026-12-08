package interfaceadapter.viewplayerstats;

import java.util.Objects;

/**
 * Holds an immutable snapshot of the statistics page's display values.
 *
 * <p>The presenter supplies formatted text for the view to display.
 */
public final class ViewPlayerStatsState {

    /**
     * Identifies the player shown on the statistics page.
     */
    private final String playerId;
    /**
     * Contains the formatted total number of games played.
     */
    private final String gamesPlayedText;
    /**
     * Contains the formatted number of games won.
     */

    private final String gameWinText;
    /**
     * Contains the formatted win percentage, such as 60%.
     */

    private final String winRateText;
    /**
     * Contains the formatted number of UNO declarations.
     */

    private final String unoCallsMadeText;
    /**
     * Contains an error message, or an empty string when no error exists.
     */

    private final String errorMessage;

    /**
     * Creates an empty state for the initial or logged-out display.
     */
    public ViewPlayerStatsState() {
        this("",
                "",
                "",
                "",
                "",
                "");
    }

    /**
     * Creates a statistics display state with the supplied values.
     *
     * @param playerId         the player's identifier
     * @param gamesPlayedText  the formatted number of games played
     * @param gameWinText      the formatted number of games won
     * @param winRateText      the formatted win percentage
     * @param unoCallsMadeText the formatted number of UNO declarations
     * @param errorMessage     the error message, or an empty string for success
     * @throws NullPointerException if an argument is null
     */
    public ViewPlayerStatsState(String playerId,
                                String gamesPlayedText,
                                String gameWinText,
                                String winRateText,
                                String unoCallsMadeText,
                                String errorMessage) {
        this.playerId = Objects.requireNonNull(playerId);
        this.gamesPlayedText = Objects.requireNonNull(gamesPlayedText);
        this.gameWinText = Objects.requireNonNull(gameWinText);
        this.winRateText = Objects.requireNonNull(winRateText);
        this.unoCallsMadeText = Objects.requireNonNull(unoCallsMadeText);
        this.errorMessage = Objects.requireNonNull(errorMessage);
    }

    public String getPlayerId() {
        return playerId;
    }

    public String getGamesPlayedText() {
        return gamesPlayedText;
    }

    public String getGameWinText() {
        return gameWinText;
    }

    public String getWinRateText() {
        return winRateText;
    }

    public String getUnoCallsMadeText() {
        return unoCallsMadeText;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
