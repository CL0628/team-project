package interactorUnitTests;

import entity.PlayerDataFactory;
import entity.playerData;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import usecase.signup.SignupDataAccessInterface;
import usecase.signup.SignupInputData;
import usecase.signup.SignupInteractor;
import usecase.signup.SignupOutputBoundary;
import usecase.signup.SignupOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the Sign Up use case, using an in-memory data access object
 * and a presenter that records what it was asked to show.
 */
class SignupInteractorTest {

  private final InMemorySignupDataAccess dao = new InMemorySignupDataAccess();
  private final RecordingPresenter presenter = new RecordingPresenter();
  private final SignupInteractor interactor =
      new SignupInteractor(dao, presenter, new PlayerDataFactory());

  @Test
  void validSignupSavesPlayerAndShowsSuccess() {
    interactor.execute(new SignupInputData("alice", "secret", "secret"));

    assertNotNull(presenter.successData);
    assertEquals("alice", presenter.successData.getUsername());
    assertNull(presenter.failMessage);

    final playerData saved = dao.players.get("alice");
    assertNotNull(saved);
    assertEquals("alice", saved.getId());
    assertEquals("secret", saved.getPassword());
    assertEquals(0, saved.getGamesPlayed());
    assertEquals(0, saved.getGameWin());
  }

  @Test
  void nullUsernameFails() {
    interactor.execute(new SignupInputData(null, "secret", "secret"));
    assertFailedWith("Please choose a username.");
  }

  @Test
  void blankUsernameFails() {
    interactor.execute(new SignupInputData("   ", "secret", "secret"));
    assertFailedWith("Please choose a username.");
  }

  @Test
  void usernameWithLeadingSpaceFails() {
    interactor.execute(new SignupInputData(" alice", "secret", "secret"));
    assertFailedWith("Username can't start or end with a space.");
  }

  @Test
  void usernameWithTrailingSpaceFails() {
    interactor.execute(new SignupInputData("alice ", "secret", "secret"));
    assertFailedWith("Username can't start or end with a space.");
  }

  @Test
  void usernameWithInnerSpaceIsAllowed() {
    interactor.execute(new SignupInputData("alice smith", "secret", "secret"));
    assertNotNull(presenter.successData);
    assertTrue(dao.players.containsKey("alice smith"));
  }

  @Test
  void nullPasswordFails() {
    interactor.execute(new SignupInputData("alice", null, null));
    assertFailedWith("Please choose a password.");
  }

  @Test
  void blankPasswordFails() {
    interactor.execute(new SignupInputData("alice", "   ", "   "));
    assertFailedWith("Please choose a password.");
  }

  @Test
  void mismatchedPasswordsFail() {
    interactor.execute(new SignupInputData("alice", "secret", "Secret"));
    assertFailedWith("Passwords don't match.");
  }

  @Test
  void nullRepeatPasswordFails() {
    interactor.execute(new SignupInputData("alice", "secret", null));
    assertFailedWith("Passwords don't match.");
  }

  @Test
  void takenUsernameFailsAndKeepsOriginalAccount() {
    final playerData original = new playerData("alice", "original");
    dao.players.put("alice", original);

    interactor.execute(new SignupInputData("alice", "other", "other"));

    assertFailedWith("The username \"alice\" is already taken.");
    assertEquals("original", dao.players.get("alice").getPassword());
  }

  @Test
  void usernameCheckIsCaseSensitive() {
    dao.players.put("alice", new playerData("alice", "original"));

    interactor.execute(new SignupInputData("Alice", "secret", "secret"));

    assertNotNull(presenter.successData);
    assertEquals(2, dao.players.size());
  }

  @Test
  void validationHappensBeforeLookingUpTheUsername() {
    interactor.execute(new SignupInputData("alice", "secret", "different"));
    assertFalse(dao.existsCalled);
  }

  @Test
  void switchToLoginViewIsPassedToPresenter() {
    interactor.switchToLoginView();
    assertTrue(presenter.switchedToLogin);
    assertNull(presenter.successData);
    assertNull(presenter.failMessage);
  }

  private void assertFailedWith(String expectedMessage) {
    assertEquals(expectedMessage, presenter.failMessage);
    assertNull(presenter.successData);
    assertEquals(0, dao.saveCount, "Nothing should be saved when sign up fails");
  }

  private static final class InMemorySignupDataAccess implements SignupDataAccessInterface {
    private final Map<String, playerData> players = new HashMap<>();
    private int saveCount;
    private boolean existsCalled;

    @Override
    public boolean existsById(String username) {
      existsCalled = true;
      return players.containsKey(username);
    }

    @Override
    public void save(playerData player) {
      saveCount++;
      players.put(player.getId(), player);
    }
  }

  private static final class RecordingPresenter implements SignupOutputBoundary {
    private SignupOutputData successData;
    private String failMessage;
    private boolean switchedToLogin;

    @Override
    public void prepareSuccessView(SignupOutputData outputData) {
      successData = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      failMessage = errorMessage;
    }

    @Override
    public void switchToLoginView() {
      switchedToLogin = true;
    }
  }
}
