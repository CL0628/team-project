package interfaceadapterTests;

import interfaceadapter.ViewManagerModel;
import interfaceadapter.completegame.CompleteGameState;
import interfaceadapter.completegame.CompleteGameViewModel;
import interfaceadapter.lobby.LobbyViewModel;
import interfaceadapter.login.LoginViewModel;
import interfaceadapter.logout.LogoutController;
import interfaceadapter.logout.LogoutPresenter;
import interfaceadapter.viewplayerstats.ViewPlayerStatsState;
import interfaceadapter.viewplayerstats.ViewPlayerStatsViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the Log Out presenter and controller.
 */
class LogoutAdapterTest {

  private ViewManagerModel viewManagerModel;
  private LoginViewModel loginViewModel;
  private LobbyViewModel lobbyViewModel;
  private ViewPlayerStatsViewModel statsViewModel;
  private CompleteGameViewModel completeGameViewModel;
  private LogoutPresenter presenter;
  private int loginNotifications;
  private int lobbyNotifications;
  private int viewChanges;

  @BeforeEach
  void setUp() {
    viewManagerModel = new ViewManagerModel();
    loginViewModel = new LoginViewModel();
    lobbyViewModel = new LobbyViewModel();
    statsViewModel = new ViewPlayerStatsViewModel();
    completeGameViewModel = new CompleteGameViewModel();
    presenter = new LogoutPresenter(viewManagerModel, loginViewModel, lobbyViewModel,
        statsViewModel, completeGameViewModel);

    loginViewModel.addListener(() -> loginNotifications++);
    lobbyViewModel.addListener(() -> lobbyNotifications++);
    viewManagerModel.addListener(() -> viewChanges++);
  }

  @Test
  void logoutWipesThePreviousPlayersDataFromEveryScreen() {
    loginViewModel.getState().setUsername("alice");
    loginViewModel.getState().setPassword("secret");
    lobbyViewModel.getState().setUsername("alice");
    statsViewModel.setStats(new ViewPlayerStatsState("alice", "10", "4", "40%", "3", ""));
    completeGameViewModel.setState(new CompleteGameState("You won!", "alice", "", true));

    presenter.prepareSuccessView();

    assertEquals("", loginViewModel.getState().getUsername());
    assertEquals("", loginViewModel.getState().getPassword());
    assertEquals("", lobbyViewModel.getState().getUsername());
    assertEquals("", statsViewModel.getStats().getPlayerId());
    assertEquals("", statsViewModel.getStats().getGameWinText());
    assertEquals("", completeGameViewModel.getState().getWinnerText());
    assertFalse(completeGameViewModel.getState().isResultSaved());
  }

  @Test
  void logoutShowsTheLoginScreen() {
    viewManagerModel.setState(LobbyViewModel.VIEW_NAME);

    presenter.prepareSuccessView();

    assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());
    assertEquals(1, viewChanges);
    assertEquals(1, loginNotifications);
    assertEquals(1, lobbyNotifications);
  }

  @Test
  void presenterRejectsMissingViewModels() {
    assertThrows(NullPointerException.class, () -> new LogoutPresenter(
        null, loginViewModel, lobbyViewModel, statsViewModel, completeGameViewModel));
    assertThrows(NullPointerException.class, () -> new LogoutPresenter(
        viewManagerModel, null, lobbyViewModel, statsViewModel, completeGameViewModel));
    assertThrows(NullPointerException.class, () -> new LogoutPresenter(
        viewManagerModel, loginViewModel, null, statsViewModel, completeGameViewModel));
    assertThrows(NullPointerException.class, () -> new LogoutPresenter(
        viewManagerModel, loginViewModel, lobbyViewModel, null, completeGameViewModel));
    assertThrows(NullPointerException.class, () -> new LogoutPresenter(
        viewManagerModel, loginViewModel, lobbyViewModel, statsViewModel, null));
  }

  @Test
  void controllerRunsTheInteractorOncePerClick() {
    final int[] runs = {0};
    final LogoutController controller = new LogoutController(() -> runs[0]++);

    controller.execute();
    controller.execute();

    assertEquals(2, runs[0]);
  }

  @Test
  void controllerRejectsMissingInteractor() {
    final NullPointerException error = assertThrows(NullPointerException.class,
        () -> new LogoutController(null));
    assertEquals("Logout interactor cannot be null.", error.getMessage());
  }
}
