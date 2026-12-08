package app;

import dataaccess.FilePlayerDataAccessObject;
import dataaccess.HttpTransport;
import dataaccess.InMemoryGameDataAccessObject;
import dataaccess.LocalLeaderboardDataAccessObject;
import dataaccess.LootLockerLeaderboardDataAccessObject;
import entity.DeckFactory;
import entity.GameFactory;
import entity.PlayerDataFactory;
import entity.PlayerFactory;
import interfaceadapter.ViewManagerModel;
import interfaceadapter.botturns.BotTurnsController;
import interfaceadapter.botturns.BotTurnsPresenter;
import interfaceadapter.completegame.CompleteGameController;
import interfaceadapter.completegame.CompleteGamePresenter;
import interfaceadapter.completegame.CompleteGameTrigger;
import interfaceadapter.completegame.CompleteGameViewModel;
import interfaceadapter.declareuno.DeclareUnoController;
import interfaceadapter.declareuno.DeclareUnoPresenter;
import interfaceadapter.drawcard.DrawCardController;
import interfaceadapter.drawcard.DrawCardPresenter;
import interfaceadapter.ingame.InGameViewModel;
import interfaceadapter.leaderboard.LeaderboardController;
import interfaceadapter.leaderboard.LeaderboardPresenter;
import interfaceadapter.leaderboard.LeaderboardViewModel;
import interfaceadapter.lobby.LobbyViewModel;
import interfaceadapter.login.LoginController;
import interfaceadapter.login.LoginPresenter;
import interfaceadapter.login.LoginViewModel;
import interfaceadapter.logout.LogoutController;
import interfaceadapter.logout.LogoutPresenter;
import interfaceadapter.playcard.PlayCardController;
import interfaceadapter.playcard.PlayCardPresenter;
import interfaceadapter.signup.SignupController;
import interfaceadapter.signup.SignupPresenter;
import interfaceadapter.signup.SignupViewModel;
import interfaceadapter.startgame.StartGameController;
import interfaceadapter.startgame.StartGamePresenter;
import interfaceadapter.viewplayerstats.ViewPlayerStatsViewModel;
import java.awt.CardLayout;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import usecase.botturns.BotTurnsInputBoundary;
import usecase.botturns.BotTurnsInteractor;
import usecase.botturns.BotTurnsOutputBoundary;
import usecase.completegame.CompleteGameInputBoundary;
import usecase.completegame.CompleteGameInteractor;
import usecase.completegame.CompleteGameOutputBoundary;
import usecase.declareuno.DeclareUnoInputBoundary;
import usecase.declareuno.DeclareUnoInteractor;
import usecase.declareuno.DeclareUnoOutputBoundary;
import usecase.drawcard.DrawCardInputBoundary;
import usecase.drawcard.DrawCardInteractor;
import usecase.drawcard.DrawCardOutputBoundary;
import usecase.ingame.CardPlayService;
import usecase.leaderboard.LeaderboardDataAccessInterface;
import usecase.leaderboard.LeaderboardInputBoundary;
import usecase.leaderboard.LeaderboardInteractor;
import usecase.leaderboard.LeaderboardOutputBoundary;
import usecase.login.LoginInputBoundary;
import usecase.login.LoginInteractor;
import usecase.login.LoginOutputBoundary;
import usecase.logout.LogoutInputBoundary;
import usecase.logout.LogoutInteractor;
import usecase.logout.LogoutOutputBoundary;
import usecase.playcard.PlayCardInputBoundary;
import usecase.playcard.PlayCardInteractor;
import usecase.playcard.PlayCardOutputBoundary;
import usecase.signup.SignupInputBoundary;
import usecase.signup.SignupInteractor;
import usecase.signup.SignupOutputBoundary;
import usecase.startgame.StartGameInputBoundary;
import usecase.startgame.StartGameInteractor;
import usecase.startgame.StartGameOutputBoundary;
import view.CompleteGameView;
import view.GameSetupView;
import view.InGameView;
import view.LeaderboardView;
import view.LobbyView;
import view.LoginView;
import view.SignupView;
import view.ViewManager;
import view.ViewPlayerStatsView;

/**
 * Builds the application: creates every layer and wires them together.
 * This is the only class that knows about all the concrete classes.
 *
 * <p>To add a feature: write an addXView() method that creates the view model and view
 * and adds the view to cardPanel under VIEW_NAME, and an addXUseCase() method that
 * creates the presenter, interactor and controller and gives the controller to the
 * view. Then call both from Main.
 */
public class AppBuilder {

    /** Where player accounts and stats are saved, relative to where the app is run. */
    private static final String PLAYER_FILE = "players.csv";

    /** Environment variable holding the LootLocker game API key. */
    private static final String LOOTLOCKER_GAME_KEY_VARIABLE = "LOOTLOCKER_GAME_KEY";
    /** The key of the wins leaderboard in the LootLocker console. */
    private static final String LOOTLOCKER_LEADERBOARD_KEY = "uno_leaderboard";
    /** File next to players.csv that can hold the key instead (game_key=...). */
    private static final String LOOTLOCKER_KEY_FILE = "lootlocker.properties";

    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final ViewManager viewManager =
            new ViewManager(cardPanel, cardLayout, viewManagerModel);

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
     *
     * @param players the player file, used when there is no LootLocker key
     * @return the leaderboard data source to use
     */
    private static LeaderboardDataAccessInterface createLeaderboardDataAccess(
            FilePlayerDataAccessObject players) {
        final String gameKey = findLootLockerGameKey();
        if (gameKey == null) {
            System.out.println("Leaderboard: no LootLocker key found, using players.csv. "
                    + "Looked for " + LOOTLOCKER_GAME_KEY_VARIABLE + " and "
                    + Path.of(LOOTLOCKER_KEY_FILE).toAbsolutePath());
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
        } catch (IOException e) {
            System.err.println("Leaderboard: couldn't read " + keyFile.toAbsolutePath()
                    + ": " + e.getMessage());
            return null;
        }
        final String fromFile = properties.getProperty("game_key");
        return fromFile == null || fromFile.isBlank() ? null : fromFile.trim();
    }

    /**
     * Reloads the leaderboard, remembers where to go back to, and shows it.
     *
     * @param controller the leaderboard controller
     * @param returnView the view name the back button returns to
     */
    private void openLeaderboard(LeaderboardController controller, String returnView) {
        leaderboardReturnView = returnView;
        controller.execute();
        viewManagerModel.setState(LeaderboardViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    /**
     * Adds the in-game screen.
     *
     * @return this builder
     */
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
        final LoginController loginController = new LoginController(loginInteractor);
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
        final SignupController signupController = new SignupController(signupInteractor);
        signupView.setSignupController(signupController);
        return this;
    }

    /**
     * Wires the Play Card use case to the in-game screen.
     *
     * @return this builder
     */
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
        final StartGameController startGameController =
                new StartGameController(startGameInteractor);

        lobbyView.addStartGameListener(event -> {
            final Integer cardsDealt = GameSetupView.showDialog(lobbyView);
            if (cardsDealt != null) {
                startGameController.execute(
                        lobbyViewModel.getState().getUsername(),
                        cardsDealt);
            }
        });
        return this;
    }

    /**
     * Wires the Declare UNO use case to the in-game screen.
     *
     * @return this builder
     */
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

    /**
     * Wires the Draw Card use case to the in-game screen.
     *
     * @return this builder
     */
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

    /**
     * Wires the bots' turns to the in-game screen.
     *
     * @return this builder
     */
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