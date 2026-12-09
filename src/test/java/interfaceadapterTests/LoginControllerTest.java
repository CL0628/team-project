package interfaceadapterTests;

import interfaceadapter.login.LoginController;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import usecase.login.LoginInputBoundary;
import usecase.login.LoginInputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests that the Log In controller passes requests to the use case.
 */
class LoginControllerTest {

  @Test
  void executeSendsOneRequestToTheInteractor() {
    final RecordingInteractor interactor = new RecordingInteractor();

    new LoginController(interactor).execute("alice", "secret");

    assertEquals(1, interactor.inputs.size());
    assertNotNull(interactor.inputs.get(0));
  }

  @Test
  void switchToSignupViewIsForwarded() {
    final RecordingInteractor interactor = new RecordingInteractor();

    new LoginController(interactor).switchToSignupView();

    assertTrue(interactor.switchedToSignup);
    assertTrue(interactor.inputs.isEmpty());
  }

  private static final class RecordingInteractor implements LoginInputBoundary {
    private final List<LoginInputData> inputs = new ArrayList<>();
    private boolean switchedToSignup;

    @Override
    public void execute(LoginInputData inputData) {
      inputs.add(inputData);
    }

    @Override
    public void switchToSignupView() {
      switchedToSignup = true;
    }
  }
}
