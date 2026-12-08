import app.AppBuilder;
import javax.swing.JFrame;

/**
 * Starts the UNO Desktop application.
 */
public class Main {

    /**
     * Builds the application window and shows it.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        final JFrame application = new AppBuilder()
                .addLoginView()
                .addSignupView()
                .addLobbyView()
                .addInGameView()
                .addBotTurnsUseCase()
                .addDrawCardUseCase()
                .addViewPlayerStatsView()
                .addLoginUseCase()
                .addSignupUseCase()
                .addStartGameUseCase()
                .addPlayCardUseCase()
                .addDeclareUnoUseCase()
                .addLeaderboardView()
                .addLeaderboardUseCase()
                .addCompleteGameView()
                .addLogoutUseCase()
                .build();

        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}