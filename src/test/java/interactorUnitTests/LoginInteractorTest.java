package interactorUnitTests;

import entity.playerData;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import usecase.login.LoginDataAccessInterface;
import usecase.login.LoginInputData;
import usecase.login.LoginInteractor;
import usecase.login.LoginOutputBoundary;
import usecase.login.LoginOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the Log In use case, using an in-memory data access object
 * and a presenter that records what it was asked to show.
 */
class LoginInteractorTest {

  private final InMemoryLoginDataAccess dao = new InMemoryLoginDataAccess();
  private final RecordingPresenter presenter = new RecordingPresenter();
  private final LoginInteractor interactor = new LoginInteractor(dao, presenter);

  @Test
  void correctCredentialsLogInAndSetCurrentPlayer() {
    dao.players.put("alice", new playerData("alice", "secret"));

    interactor.execute(new LoginInputData("alice", "secret"));

    assertNotNull(presenter.successData);
    assertEquals("alice", presenter.successData.getUsername());
    assertNull(presenter.failMessage);
    assertEquals("alice", dao.currentPlayerId);
  }

  @Test
  void nullUsernameFails() {
    interactor.execute(new LoginInputData(null, "secret"));
    assertFailedWith("Please enter your username.");
  }

  @Test
  void blankUsernameFails() {
    interactor.execute(new LoginInputData("  ", "secret"));
    assertFailedWith("Please enter your username.");
  }

  @Test
  void nullPasswordFails() {
    interactor.execute(new LoginInputData("alice", null));
    assertFailedWith("Please enter your password.");
  }

  @Test
  void emptyPasswordFails() {
    interactor.execute(new LoginInputData("alice", ""));
    assertFailedWith("Please enter your password.");
  }

  @Test
  void unknownUserFails() {
    interactor.execute(new LoginInputData("bob", "secret"));
    assertFailedWith("No account found for \"bob\".");
  }

  @Test
  void wrongPasswordFails() {
    dao.players.put("alice", new playerData("alice", "secret"));

    interactor.execute(new LoginInputData("alice", "wrong"));

    assertFailedWith("Incorrect password.");
  }

  @Test
  void passwordCheckIsCaseSensitive() {
    dao.players.put("alice", new playerData("alice", "secret"));

    interactor.execute(new LoginInputData("alice", "SECRET"));

    assertFailedWith("Incorrect password.");
  }

  @Test
  void usernameLookupIsCaseSensitive() {
    dao.players.put("alice", new playerData("alice", "secret"));

    interactor.execute(new LoginInputData("Alice", "secret"));

    assertFailedWith("No account found for \"Alice\".");
  }

  @Test
  void failedLoginKeepsPreviouslyLoggedInPlayer() {
    dao.players.put("alice", new playerData("alice", "secret"));
    dao.currentPlayerId = "someone-else";

    interactor.execute(new LoginInputData("alice", "wrong"));

    assertEquals("someone-else", dao.currentPlayerId);
  }

  @Test
  void switchToSignupViewIsPassedToPresenter() {
    interactor.switchToSignupView();
    assertTrue(presenter.switchedToSignup);
    assertNull(presenter.successData);
    assertNull(presenter.failMessage);
  }

  private void assertFailedWith(String expectedMessage) {
    assertEquals(expectedMessage, presenter.failMessage);
    assertNull(presenter.successData);
    assertEquals(0, dao.setCurrentCount, "No one should be logged in when login fails");
  }

  private static final class InMemoryLoginDataAccess implements LoginDataAccessInterface {
    private final Map<String, playerData> players = new HashMap<>();
    private String currentPlayerId;
    private int setCurrentCount;

    @Override
    public boolean existsById(String username) {
      return players.containsKey(username);
    }

    @Override
    public playerData getPlayerData(String username) {
      return players.get(username);
    }

    @Override
    public void setCurrentPlayerId(String username) {
      setCurrentCount++;
      currentPlayerId = username;
    }
  }

  private static final class RecordingPresenter implements LoginOutputBoundary {
    private LoginOutputData successData;
    private String failMessage;
    private boolean switchedToSignup;

    @Override
    public void prepareSuccessView(LoginOutputData outputData) {
      successData = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      failMessage = errorMessage;
    }

    @Override
    public void switchToSignupView() {
      switchedToSignup = true;
    }
  }
}
