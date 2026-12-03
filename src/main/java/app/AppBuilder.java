package app;

import data_access.FilePlayerDataAccessObject;
import data_access.InMemoryGameDataAccessObject;
import entity.DeckFactory;
import entity.GameFactory;
import entity.PlayerDataFactory;
import entity.PlayerFactory;
import interface_adapter.*;
import interface_adapter.login.*;
import interface_adapter.signup.*;
import interface_adapter.viewplayerstats.*;
import interface_adapter.declareuno.*;
import interface_adapter.playcard.*;
import interface_adapter.ingame.*;
import interface_adapter.lobby.*;
import interface_adapter.startgame.*;
import interface_adapter.drawcard.DrawCardController;
import interface_adapter.drawcard.DrawCardPresenter;
import interface_adapter.completegame.*;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;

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

import view.*;

import javax.swing.*;
import java.awt.*;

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

    private final BotTurnsInputBoundary botTurns =
            new BotTurnsInteractor(cardPlayService);

    private LoginViewModel loginViewModel;
    private LoginView loginView;
    private SignupViewModel signupViewModel;
    private SignupView signupView;
    private LobbyViewModel lobbyViewModel;
    private LobbyView lobbyView;
    private InGameView inGameView;
    private InGameViewModel inGameViewModel;
    private CompleteGameController completeGameController;
    private ViewPlayerStatsViewModel statsViewModel;
    private CompleteGameViewModel completeGameViewModel;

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

        final ViewPlayerStatsView statsView =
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
     * Creates and registers the completion screen using the shared DAOs.
     */
    public AppBuilder addCompleteGameView() {
        completeGameViewModel = new CompleteGameViewModel();

        final CompleteGameOutputBoundary completeGamePresenter =
                new CompleteGamePresenter(
                        viewManagerModel, completeGameViewModel);

        final CompleteGameInputBoundary completeGameInteractor =
                new CompleteGameInteractor(
                        gameDataAccessObject,
                        playerDataAccessObject,
                        playerDataAccessObject,
                        completeGamePresenter);

        completeGameController =
                new CompleteGameController(completeGameInteractor);

        final CompleteGameView completeGameView =
                new CompleteGameView(
                        completeGameViewModel, completeGameController);

        completeGameView.addBackListener(event -> {
            viewManagerModel.setState(LobbyViewModel.VIEW_NAME);
            viewManagerModel.notifyViewChanged();
        });

        cardPanel.add(
                completeGameView, CompleteGameViewModel.VIEW_NAME);

        inGameViewModel.addListener(new CompleteGameTrigger(
                inGameViewModel, completeGameController));

        return this;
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
                gameDataAccessObject, playCardOutputBoundary, cardPlayService, botTurns);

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

        lobbyView.addStartGameListener(event -> {
            Integer cardsDealt = GameSetupView.showDialog(lobbyView);

            if (cardsDealt != null) {
                startGameController.execute(
                        lobbyViewModel.getState().getUsername(),
                        cardsDealt
                );
            }
        });
        return this;
    }

    public AppBuilder addDeclareUnoUseCase() {

        final DeclareUnoOutputBoundary presenter =
                new DeclareUnoPresenter(inGameViewModel);

        final DeclareUnoInputBoundary interactor =
                new DeclareUnoInteractor(gameDataAccessObject, presenter, botTurns);

        final DeclareUnoController controller =
                new DeclareUnoController(interactor);

        inGameView.setDeclareUnoController(controller);

        return this;
    }

    /**
     * Connects the Draw Card use case to the in-game view.
     *
     * @return this builder
     */
    public AppBuilder addDrawCardUseCase() {
        final DrawCardOutputBoundary presenter =
                new DrawCardPresenter(inGameViewModel);

        final DrawCardInputBoundary interactor =
                new DrawCardInteractor(gameDataAccessObject, presenter, botTurns);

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
     * Connects the lobby's username button to the Logout use case.
     * Call after the login, lobby, statistics and completion views
     * have been created.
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
                new LogoutInteractor(
                        playerDataAccessObject,
                        presenter);

        final LogoutController controller =
                new LogoutController(interactor);

        lobbyView.addLogoutListener(
                event -> controller.execute());

        return this;
    }
}
