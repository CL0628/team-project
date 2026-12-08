package interactorIntegrationTests;

import dataaccess.FilePlayerDataAccessObject;
import entity.PlayerDataFactory;
import interfaceadapter.ViewManagerModel;
import interfaceadapter.completegame.CompleteGameViewModel;
import interfaceadapter.lobby.LobbyViewModel;
import interfaceadapter.login.LoginController;
import interfaceadapter.login.LoginPresenter;
import interfaceadapter.login.LoginViewModel;
import interfaceadapter.logout.LogoutController;
import interfaceadapter.logout.LogoutPresenter;
import interfaceadapter.signup.SignupController;
import interfaceadapter.signup.SignupPresenter;
import interfaceadapter.signup.SignupViewModel;
import interfaceadapter.viewplayerstats.ViewPlayerStatsViewModel;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import usecase.login.LoginInteractor;
import usecase.logout.LogoutInteractor;
import usecase.signup.SignupInteractor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs sign up, log in and log out together through the real controllers,
 * interactors, presenters, view models and CSV data access object,
 * the same way AppBuilder wires them.
 */
class AccountFlowIntegrationTest {

  @Test
  void newPlayerCanSignUpLogInAndLogOut(@TempDir Path dir) throws IOException {
    final App app = new App(dir.resolve("players.csv"));

    app.signup.execute("judy", "secret", "secret");

    assertEquals(LoginViewModel.VIEW_NAME, app.viewManager.getCurrentViewName());
    assertEquals("judy", app.loginViewModel.getState().getUsername(),
        "Login form should be prefilled with the new username");
    assertTrue(Files.readAllLines(app.csv, StandardCharsets.UTF_8).contains("judy,secret,0,0,0"));

    app.login.execute("judy", "secret");

    assertEquals(LobbyViewModel.VIEW_NAME, app.viewManager.getCurrentViewName());
    assertEquals("judy", app.lobbyViewModel.getState().getUsername());
    assertEquals("judy", app.dao.getCurrentPlayerId());

    app.logout.execute();

    assertEquals(LoginViewModel.VIEW_NAME, app.viewManager.getCurrentViewName());
    assertNull(app.dao.getCurrentPlayerId());
    assertEquals("", app.lobbyViewModel.getState().getUsername());
  }

  @Test
  void accountIsStillThereAfterRestartingTheApp(@TempDir Path dir) {
    final Path csv = dir.resolve("players.csv");
    new App(csv).signup.execute("judy", "secret", "secret");

    final App restarted = new App(csv);
    restarted.login.execute("judy", "secret");

    assertEquals(LobbyViewModel.VIEW_NAME, restarted.viewManager.getCurrentViewName());
    assertEquals("judy", restarted.dao.getCurrentPlayerId());
  }

  @Test
  void takenUsernameIsRejectedEvenAfterRestart(@TempDir Path dir) throws IOException {
    final Path csv = dir.resolve("players.csv");
    new App(csv).signup.execute("judy", "secret", "secret");

    final App restarted = new App(csv);
    restarted.viewManager.setState(SignupViewModel.VIEW_NAME);
    restarted.signup.execute("judy", "other", "other");

    assertEquals("The username \"judy\" is already taken.",
        restarted.signupViewModel.getState().getSignupError());
    assertEquals(SignupViewModel.VIEW_NAME, restarted.viewManager.getCurrentViewName());
    final List<String> lines = Files.readAllLines(csv, StandardCharsets.UTF_8);
    assertEquals(2, lines.size(), "Header plus the one original account");
    assertTrue(lines.contains("judy,secret,0,0,0"));
  }

  @Test
  void wrongPasswordShowsErrorAndDoesNotLogIn(@TempDir Path dir) {
    final App app = new App(dir.resolve("players.csv"));
    app.signup.execute("judy", "secret", "secret");

    app.login.execute("judy", "wrong");

    assertEquals("Incorrect password.", app.loginViewModel.getState().getLoginError());
    assertEquals(LoginViewModel.VIEW_NAME, app.viewManager.getCurrentViewName());
    assertNull(app.dao.getCurrentPlayerId());
  }

  @Test
  void errorIsClearedWhenMovingBetweenLoginAndSignup(@TempDir Path dir) {
    final App app = new App(dir.resolve("players.csv"));
    app.login.execute("nobody", "pw");
    assertEquals("No account found for \"nobody\".", app.loginViewModel.getState().getLoginError());

    app.login.switchToSignupView();
    assertEquals(SignupViewModel.VIEW_NAME, app.viewManager.getCurrentViewName());
    assertEquals("", app.loginViewModel.getState().getLoginError());

    app.signup.execute("judy", "a", "b");
    assertEquals("Passwords don't match.", app.signupViewModel.getState().getSignupError());

    app.signup.switchToLoginView();
    assertEquals(LoginViewModel.VIEW_NAME, app.viewManager.getCurrentViewName());
    assertEquals("", app.signupViewModel.getState().getSignupError());
  }

  @Test
  void secondPlayerCanLogInAfterFirstLogsOut(@TempDir Path dir) {
    final App app = new App(dir.resolve("players.csv"));
    app.signup.execute("judy", "pw1", "pw1");
    app.signup.execute("cathy", "pw2", "pw2");

    app.login.execute("judy", "pw1");
    app.logout.execute();
    app.login.execute("cathy", "pw2");

    assertEquals("cathy", app.dao.getCurrentPlayerId());
    assertEquals("cathy", app.lobbyViewModel.getState().getUsername());
  }

  /** The account screens wired together like AppBuilder does. */
  private static final class App {
    private final Path csv;
    private final FilePlayerDataAccessObject dao;
    private final ViewManagerModel viewManager = new ViewManagerModel();
    private final SignupViewModel signupViewModel = new SignupViewModel();
    private final LoginViewModel loginViewModel = new LoginViewModel();
    private final LobbyViewModel lobbyViewModel = new LobbyViewModel();
    private final SignupController signup;
    private final LoginController login;
    private final LogoutController logout;

    App(Path csv) {
      this.csv = csv;
      this.dao = new FilePlayerDataAccessObject(csv.toString());
      signup = new SignupController(new SignupInteractor(dao,
          new SignupPresenter(viewManager, signupViewModel, loginViewModel),
          new PlayerDataFactory()));
      login = new LoginController(new LoginInteractor(dao,
          new LoginPresenter(viewManager, loginViewModel, signupViewModel, lobbyViewModel)));
      logout = new LogoutController(new LogoutInteractor(dao,
          new LogoutPresenter(viewManager, loginViewModel, lobbyViewModel,
              new ViewPlayerStatsViewModel(), new CompleteGameViewModel())));
    }
  }
}
