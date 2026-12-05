package app;

import data_access.FilePlayerDataAccessObject;
import data_access.HttpTransport;
import data_access.InMemoryGameDataAccessObject;
import data_access.LocalLeaderboardDataAccessObject;
import data_access.LootLockerLeaderboardDataAccessObject;
import entity.DeckFactory;
import entity.GameFactory;
import entity.PlayerDataFactory;
import entity.PlayerFactory;
import interface_adapter.*;
import interface_adapter.drawcard.DrawCardController;
import interface_adapter.drawcard.DrawCardPresenter;
import interface_adapter.login.*;
import interface_adapter.signup.*;
import interface_adapter.viewplayerstats.*;
import interface_adapter.declareuno.*;
import interface_adapter.playcard.*;
import interface_adapter.ingame.*;
import interface_adapter.lobby.*;
import interface_adapter.leaderboard.*;
import interface_adapter.startgame.*;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.completegame.CompleteGameViewModel;
import interface_adapter.completegame.CompleteGameController;
import interface_adapter.completegame.CompleteGamePresenter;
import interface_adapter.completegame.CompleteGameTrigger;
import interface_adapter.botturns.BotTurnsController;
import interface_adapter.botturns.BotTurnsPresenter;

import use_case.login.*;
import use_case.signup.*;
import use_case.ingame.*;
import use_case.playcard.*;
import use_case.declareUno.*;
import use_case.drawcard.*;
import use_case.startgame.*;
import use_case.viewplayerstats.*;
import use_case.completegame.*;
import use_case.logout.LogoutInputBoundary;
import use_case.logout.LogoutInteractor;
import use_case.logout.LogoutOutputBoundary;
import use_case.ingame.CardPlayService;
import use_case.botturns.BotTurnsInputBoundary;
import use_case.botturns.BotTurnsInteractor;
import use_case.leaderboard.*;
import use_case.botturns.BotTurnsOutputBoundary;

import view.*;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Builds the application: creates every layer and wires them together.
 * This is the only class that knows about all the concrete classes.
 *
 * <p>To add a feature: write an addXView() method that creates the view model and view
 * and adds the view to cardPanel under VIEW_NAME, and an addXUseCase() method that
 * creates the presenter, interactor and controller and gives the controller to the
 * view. Then call both from Main.</p>
 */
public class AppBuilder {

    /** Where player accounts and stats are saved, relative to where the app is run. */
    private static final String PLAYER_FILE = "players.csv";

    /** Environment variable holding the LootLocker game API key. Leave unset to use players.csv. */
    private static final String LOOTLOCKER_GAME_KEY_VARIABLE = "LOOTLOCKER_GAME_KEY";
    /** The key of the wins leaderboard in the LootLocker console. */
    private static final String LOOTLOCKER_LEADERBOARD_KEY = "uno_leaderboard";
    /** File next to players.csv that can hold the key instead (game_key=...). Never commit it. */
    private static final String LOOTLOCKER_KEY_FILE = "lootlocker.properties";

    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);

    // One shared storage object, so login, sign up and stats all see the same players
    private final FilePlayerDataAccessObject playerDataAccessObject =
            new FilePlayerDataAccessObject(PLAYER_FILE);
    private final InMemoryGameDataAccessObject gameDataAccessObject =
            new InMemoryGameDataAccessObject();

    private final CardPlayService cardPlayService =
            new CardPlayService();

    private ViewPlayerStatsViewModel statsViewModel;
    private CompleteGameViewModel completeGameViewModel =
            new CompleteGameViewModel();
    private LoginViewModel loginViewModel;
    private LoginView loginView;
    private SignupViewModel signupViewModel;
    private SignupView signupView;
    private LobbyViewModel lobbyViewModel;
    private LobbyView lobbyView;
    private InGameView inGameView;
    private InGameViewModel inGameViewModel;
    private ViewPlayerStatsView statsView;
    private LeaderboardViewModel leaderboardViewModel;
    private LeaderboardView leaderboardView;
    /** The screen the leaderboard's back button returns to (the one that opened it). */
    private String leaderboardReturnView = LobbyViewModel.VIEW_NAME;


    /**
     * Creates an empty builder.
     */
    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
    }

    /**
     * Adds the login screen.
     *
     * @return this builder
     */
    public AppBuilder addLoginView() {
        loginViewModel = new LoginViewModel();
        loginView = new LoginView(loginViewModel);
        cardPanel.add(loginView, LoginViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the sign up screen.
     *
     * @return this builder
     */
    public AppBuilder addSignupView() {
        signupViewModel = new SignupViewModel();
        signupView = new SignupView(signupViewModel);
        cardPanel.add(signupView, SignupViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the (placeholder) lobby, where login goes on success.
     *
     * @return this builder
     */
    public AppBuilder addLobbyView() {
        lobbyViewModel = new LobbyViewModel();
        lobbyView = new LobbyView(lobbyViewModel);

        lobbyView.addViewStatsListener(event -> {
            statsView.refreshStatistics();
            viewManagerModel.setState(
                    ViewPlayerStatsViewModel.VIEW_NAME);
            viewManagerModel.notifyViewChanged();
        });

        cardPanel.add(lobbyView, LobbyViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Creates and registers the player statistics screen.
     *
     * @return this builder
     */
    public AppBuilder addViewPlayerStatsView() {
        statsViewModel = new ViewPlayerStatsViewModel();
        statsView =
                ViewPlayerStatsFactory.create(
                        playerDataAccessObject,
                        playerDataAccessObject,
                        statsViewModel);

        statsView.addBackListener(event -> {
            viewManagerModel.setState(LobbyViewModel.VIEW_NAME);
            viewManagerModel.notifyViewChanged();
        });

        cardPanel.add(
                statsView,
                ViewPlayerStatsViewModel.VIEW_NAME);

        return this;
    }

    /**
     * Adds the "Most Wins" leaderboard screen. Its back button returns to whichever
     * screen opened it.
     *
     * @return this builder
     */
    public AppBuilder addLeaderboardView() {
        leaderboardViewModel = new LeaderboardViewModel();
        leaderboardView = new LeaderboardView(leaderboardViewModel);

        leaderboardView.addBackListener(event -> {
            viewManagerModel.setState(leaderboardReturnView);
            viewManagerModel.notifyViewChanged();
        });

        cardPanel.add(leaderboardView, LeaderboardViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Wires the View Leaderboard use case to the stats screen's Leaderboard button.
     * Call after the stats and leaderboard views are added.
     *
     * @return this builder
     */
    public AppBuilder addLeaderboardUseCase() {
        final LeaderboardOutputBoundary leaderboardPresenter =
                new LeaderboardPresenter(leaderboardViewModel);
        final LeaderboardInputBoundary leaderboardInteractor = new LeaderboardInteractor(
                createLeaderboardDataAccess(playerDataAccessObject),
                playerDataAccessObject, playerDataAccessObject,
                leaderboardPresenter);
        final ExecutorService leaderboardLoader = Executors.newSingleThreadExecutor(runnable -> {
            final Thread thread = new Thread(runnable, "leaderboard-loader");
            thread.setDaemon(true);
            return thread;
        });
        final LeaderboardController leaderboardController =
                new LeaderboardController(leaderboardInteractor, leaderboardLoader);

        statsView.addLeaderboardListener(event ->
                openLeaderboard(leaderboardController, ViewPlayerStatsViewModel.VIEW_NAME));
        return this;
    }

    /**
     * Uses the online LootLocker leaderboard when a game key is found,
     * otherwise ranks the players saved in players.csv.
     */
    private static LeaderboardDataAccessInterface createLeaderboardDataAccess(
            FilePlayerDataAccessObject players) {
        final String gameKey = findLootLockerGameKey();
        if (gameKey == null) {
            System.out.println("Leaderboard: no LootLocker key found, using players.csv. Looked for "
                    + LOOTLOCKER_GAME_KEY_VARIABLE + " and " + Path.of(LOOTLOCKER_KEY_FILE).toAbsolutePath());
            return new LocalLeaderboardDataAccessObject(players::getAllPlayers);
        }
        System.out.println("Leaderboard: using LootLocker");
        return new LootLockerLeaderboardDataAccessObject(
                HttpTransport.javaHttpClient(), gameKey, LOOTLOCKER_LEADERBOARD_KEY);
    }

    /**
     * Finds the LootLocker game key: first the LOOTLOCKER_GAME_KEY environment variable,
     * then the game_key line in lootlocker.properties next to players.csv.
     *
     * @return the key, or null if neither is set
     */
    private static String findLootLockerGameKey() {
        final String fromEnvironment = System.getenv(LOOTLOCKER_GAME_KEY_VARIABLE);
        if (fromEnvironment != null && !fromEnvironment.isBlank()) {
            return fromEnvironment.trim();
        }
        final Path keyFile = Path.of(LOOTLOCKER_KEY_FILE);
        if (!Files.exists(keyFile)) {
            return null;
        }
        final Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(keyFile)) {
            properties.load(reader);
        }
        catch (IOException e) {
            System.err.println("Leaderboard: couldn't read " + keyFile.toAbsolutePath() + ": " + e.getMessage());
            return null;
        }
        final String fromFile = properties.getProperty("game_key");
        return fromFile == null || fromFile.isBlank() ? null : fromFile.trim();
    }

    /** Reloads the leaderboard, remembers where to go back to, and shows it. */
    private void openLeaderboard(LeaderboardController controller, String returnView) {
        leaderboardReturnView = returnView;
        controller.execute();
        viewManagerModel.setState(LeaderboardViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    public AppBuilder addInGameView() {
        inGameViewModel = new InGameViewModel();
        inGameView = new InGameView(inGameViewModel);
        cardPanel.add(inGameView, InGameViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Wires the Login use case. Call after the login, sign up and lobby views are added.
     *
     * @return this builder
     */
    public AppBuilder addLoginUseCase() {
        final LoginOutputBoundary loginPresenter = new LoginPresenter(
                viewManagerModel, loginViewModel, signupViewModel, lobbyViewModel);
        final LoginInputBoundary loginInteractor = new LoginInteractor(
                playerDataAccessObject, loginPresenter);
        LoginController loginController = new LoginController(loginInteractor);
        loginView.setLoginController(loginController);
        return this;
    }

    /**
     * Wires the Sign Up use case. Call after the login and sign up views are added.
     *
     * @return this builder
     */
    public AppBuilder addSignupUseCase() {
        final SignupOutputBoundary signupPresenter = new SignupPresenter(
                viewManagerModel, signupViewModel, loginViewModel);
        final SignupInputBoundary signupInteractor = new SignupInteractor(
                playerDataAccessObject, signupPresenter, new PlayerDataFactory());
        SignupController signupController = new SignupController(signupInteractor);
        signupView.setSignupController(signupController);
        return this;
    }

    public AppBuilder addPlayCardUseCase() {
        final PlayCardOutputBoundary playCardOutputBoundary = new PlayCardPresenter(
                viewManagerModel, inGameViewModel);

        final PlayCardInputBoundary playCardInteractor = new PlayCardInteractor(
                gameDataAccessObject, playCardOutputBoundary, cardPlayService);

        final PlayCardController playCardController = new PlayCardController(playCardInteractor);
        inGameView.setPlayCardController(playCardController);
        return this;
    }

    /**
     * Wires the Start Game action from the lobby to the start-game use case.
     *
     * @return this builder
     */
    public AppBuilder addStartGameUseCase() {
        final StartGameOutputBoundary startGamePresenter = new StartGamePresenter(
                viewManagerModel, inGameViewModel);
        final StartGameInputBoundary startGameInteractor = new StartGameInteractor(
                gameDataAccessObject, startGamePresenter, new DeckFactory(),
                new PlayerFactory(), new GameFactory());
        final StartGameController startGameController = new StartGameController(startGameInteractor);

        lobbyView.addStartGameListener(event ->
        {final Integer cardsDealt = GameSetupView.showDialog(lobbyView);

        if (cardsDealt != null) {
            startGameController.execute(
                    lobbyViewModel.getState().getUsername(),
                    cardsDealt);
        }
        });
        return this;
    }

    public AppBuilder addDeclareUnoUseCase() {

        final DeclareUnoOutputBoundary presenter =
                new DeclareUnoPresenter(inGameViewModel);

        final DeclareUnoInputBoundary interactor =
                new DeclareUnoInteractor(gameDataAccessObject, presenter);

        final DeclareUnoController controller =
                new DeclareUnoController(interactor);

        inGameView.setDeclareUnoController(controller);

        return this;
    }

    public AppBuilder addDrawCardUseCase() {
        final DrawCardOutputBoundary presenter =
                new DrawCardPresenter(inGameViewModel);

        final DrawCardInputBoundary interactor =
                new DrawCardInteractor(gameDataAccessObject, presenter);

        final DrawCardController controller =
                new DrawCardController(interactor);

        inGameView.setDrawCardController(controller);

        return this;
    }

    /**
     * Creates the window, starting on the login screen.
     *
     * @return the application window, ready to show
     */
    public JFrame build() {
        final JFrame application = new JFrame("UNO Desktop");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.add(cardPanel);

        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
        return application;
    }

    /**
     * Connects the lobby's logout action to the Logout use case.
     *
     * @return this builder
     */
    public AppBuilder addLogoutUseCase() {
        final LogoutOutputBoundary presenter =
                new LogoutPresenter(
                        viewManagerModel,
                        loginViewModel,
                        lobbyViewModel,
                        statsViewModel,
                        completeGameViewModel);

        final LogoutInputBoundary interactor =
                new LogoutInteractor(playerDataAccessObject, presenter);

        final LogoutController controller =
                new LogoutController(interactor);

        lobbyView.addLogoutListener(event -> controller.execute());
        return this;
    }
    /**
     * Creates the result screen and connects automatic game completion.
     *
     * @return this builder
     */
    public AppBuilder addCompleteGameView() {
        final CompleteGameOutputBoundary presenter =
                new CompleteGamePresenter(
                        viewManagerModel, completeGameViewModel);

        final CompleteGameInputBoundary interactor =
                new CompleteGameInteractor(
                        gameDataAccessObject,
                        playerDataAccessObject,
                        playerDataAccessObject,
                        presenter);

        final CompleteGameController controller =
                new CompleteGameController(interactor);

        final CompleteGameView completeGameView =
                new CompleteGameView(completeGameViewModel, controller);

        completeGameView.addBackListener(event -> {
            viewManagerModel.setState(LobbyViewModel.VIEW_NAME);
            viewManagerModel.notifyViewChanged();
        });

        cardPanel.add(
                completeGameView, CompleteGameViewModel.VIEW_NAME);

        inGameViewModel.addListener(
                new CompleteGameTrigger(inGameViewModel, controller));

        return this;
    }

    public AppBuilder addBotTurnsUseCase() {
        final BotTurnsOutputBoundary presenter =
                new BotTurnsPresenter(inGameViewModel);

        final BotTurnsInputBoundary interactor =
                new BotTurnsInteractor(
                        gameDataAccessObject,
                        presenter,
                        cardPlayService);

        final BotTurnsController controller =
                new BotTurnsController(interactor);

        inGameView.setBotTurnsController(controller);

        return this;
    }
}
