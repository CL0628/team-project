package interfaceadapterTests;

import interfaceadapter.ViewManagerModel;
import interfaceadapter.login.LoginState;
import interfaceadapter.login.LoginViewModel;
import interfaceadapter.signup.SignupPresenter;
import interfaceadapter.signup.SignupState;
import interfaceadapter.signup.SignupViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import usecase.signup.SignupOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Tests that the Sign Up presenter updates the right view models and switches views.
 */
class SignupPresenterTest {

  private ViewManagerModel viewManagerModel;
  private SignupViewModel signupViewModel;
  private LoginViewModel loginViewModel;
  private SignupPresenter presenter;
  private int signupNotifications;
  private int loginNotifications;
  private int viewChanges;

  @BeforeEach
  void setUp() {
    viewManagerModel = new ViewManagerModel();
    signupViewModel = new SignupViewModel();
    loginViewModel = new LoginViewModel();
    presenter = new SignupPresenter(viewManagerModel, signupViewModel, loginViewModel);

    signupViewModel.addListener(() -> signupNotifications++);
    loginViewModel.addListener(() -> loginNotifications++);
    viewManagerModel.addListener(() -> viewChanges++);
  }

  @Test
  void successPrefillsLoginUsernameAndShowsLogin() {
    presenter.prepareSuccessView(new SignupOutputData("alice"));

    final LoginState loginState = loginViewModel.getState();
    assertEquals("alice", loginState.getUsername());
    assertEquals("", loginState.getPassword());
    assertEquals("", loginState.getLoginError());
    assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());
    assertEquals(1, loginNotifications);
    assertEquals(1, viewChanges);
  }

  @Test
  void successClearsTheSignupForm() {
    final SignupState filled = signupViewModel.getState();
    filled.setUsername("alice");
    filled.setPassword("secret");
    filled.setRepeatPassword("secret");
    filled.setSignupError("old error");

    presenter.prepareSuccessView(new SignupOutputData("alice"));

    final SignupState cleared = signupViewModel.getState();
    assertNotSame(filled, cleared);
    assertEquals("", cleared.getUsername());
    assertEquals("", cleared.getPassword());
    assertEquals("", cleared.getRepeatPassword());
    assertEquals("", cleared.getSignupError());
    assertEquals(1, signupNotifications);
  }

  @Test
  void failShowsErrorAndStaysOnSignup() {
    viewManagerModel.setState(SignupViewModel.VIEW_NAME);
    final SignupState state = signupViewModel.getState();
    state.setUsername("alice");

    presenter.prepareFailView("Passwords don't match.");

    assertSame(state, signupViewModel.getState());
    assertEquals("Passwords don't match.", state.getSignupError());
    assertEquals("alice", state.getUsername(), "Typed username should be kept");
    assertEquals(SignupViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());
    assertEquals(1, signupNotifications);
    assertEquals(0, viewChanges);
    assertEquals(0, loginNotifications);
  }

  @Test
  void switchToLoginClearsErrorAndShowsLogin() {
    signupViewModel.getState().setSignupError("Passwords don't match.");

    presenter.switchToLoginView();

    assertEquals("", signupViewModel.getState().getSignupError());
    assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());
    assertEquals(1, signupNotifications);
    assertEquals(1, viewChanges);
  }
}
