package interfaceadapterTests;

import interfaceadapter.ViewManagerModel;
import interfaceadapter.lobby.LobbyViewModel;
import interfaceadapter.login.LoginPresenter;
import interfaceadapter.login.LoginState;
import interfaceadapter.login.LoginViewModel;
import interfaceadapter.signup.SignupState;
import interfaceadapter.signup.SignupViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import usecase.login.LoginOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Tests that the Log In presenter updates the right view models and switches views.
 */
class LoginPresenterTest {

  private ViewManagerModel viewManagerModel;
  private LoginViewModel loginViewModel;
  private SignupViewModel signupViewModel;
  private LobbyViewModel lobbyViewModel;
  private LoginPresenter presenter;
  private int loginNotifications;
  private int signupNotifications;
  private int lobbyNotifications;
  private int viewChanges;

  @BeforeEach
  void setUp() {
    viewManagerModel = new ViewManagerModel();
    loginViewModel = new LoginViewModel();
    signupViewModel = new SignupViewModel();
    lobbyViewModel = new LobbyViewModel();
    presenter = new LoginPresenter(viewManagerModel, loginViewModel, signupViewModel, lobbyViewModel);

    loginViewModel.addListener(() -> loginNotifications++);
    signupViewModel.addListener(() -> signupNotifications++);
    lobbyViewModel.addListener(() -> lobbyNotifications++);
    viewManagerModel.addListener(() -> viewChanges++);
  }

  @Test
  void successTellsLobbyWhoLoggedInAndShowsLobby() {
    presenter.prepareSuccessView(new LoginOutputData("alice"));

    assertEquals("alice", lobbyViewModel.getState().getUsername());
    assertEquals(LobbyViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());
    assertEquals(1, lobbyNotifications);
    assertEquals(1, viewChanges);
  }

  @Test
  void successClearsTheLoginForm() {
    final LoginState filled = loginViewModel.getState();
    filled.setUsername("alice");
    filled.setPassword("secret");
    filled.setLoginError("Incorrect password.");

    presenter.prepareSuccessView(new LoginOutputData("alice"));

    final LoginState cleared = loginViewModel.getState();
    assertNotSame(filled, cleared);
    assertEquals("", cleared.getUsername());
    assertEquals("", cleared.getPassword(), "Password must not stay in memory after login");
    assertEquals("", cleared.getLoginError());
    assertEquals(1, loginNotifications);
  }

  @Test
  void failShowsErrorAndStaysOnLogin() {
    viewManagerModel.setState(LoginViewModel.VIEW_NAME);
    final LoginState state = loginViewModel.getState();
    state.setUsername("alice");

    presenter.prepareFailView("Incorrect password.");

    assertSame(state, loginViewModel.getState());
    assertEquals("Incorrect password.", state.getLoginError());
    assertEquals("alice", state.getUsername(), "Typed username should be kept");
    assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());
    assertEquals(1, loginNotifications);
    assertEquals(0, viewChanges);
    assertEquals(0, lobbyNotifications);
  }

  @Test
  void switchToSignupClearsLoginErrorAndGivesAFreshSignupForm() {
    loginViewModel.getState().setLoginError("Incorrect password.");
    final SignupState oldSignup = signupViewModel.getState();
    oldSignup.setUsername("leftover");
    oldSignup.setSignupError("leftover error");

    presenter.switchToSignupView();

    assertEquals("", loginViewModel.getState().getLoginError());
    final SignupState freshSignup = signupViewModel.getState();
    assertNotSame(oldSignup, freshSignup);
    assertEquals("", freshSignup.getUsername());
    assertEquals("", freshSignup.getSignupError());
    assertEquals(SignupViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());
    assertEquals(1, loginNotifications);
    assertEquals(1, signupNotifications);
    assertEquals(1, viewChanges);
  }
}
