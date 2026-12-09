package interfaceadapterTests;

import interfaceadapter.signup.SignupController;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import usecase.signup.SignupInputBoundary;
import usecase.signup.SignupInputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests that the Sign Up controller passes requests to the use case.
 */
class SignupControllerTest {

  @Test
  void executeSendsOneRequestToTheInteractor() {
    final RecordingInteractor interactor = new RecordingInteractor();

    new SignupController(interactor).execute("alice", "secret", "secret");

    assertEquals(1, interactor.inputs.size());
    assertNotNull(interactor.inputs.get(0));
  }

  @Test
  void switchToLoginViewIsForwarded() {
    final RecordingInteractor interactor = new RecordingInteractor();

    new SignupController(interactor).switchToLoginView();

    assertTrue(interactor.switchedToLogin);
    assertTrue(interactor.inputs.isEmpty());
  }

  private static final class RecordingInteractor implements SignupInputBoundary {
    private final List<SignupInputData> inputs = new ArrayList<>();
    private boolean switchedToLogin;

    @Override
    public void execute(SignupInputData inputData) {
      inputs.add(inputData);
    }

    @Override
    public void switchToLoginView() {
      switchedToLogin = true;
    }
  }
}
