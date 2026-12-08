package interactorUnitTests;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import usecase.logout.LogoutInteractor;
import usecase.logout.LogoutOutputBoundary;
import usecase.logout.LogoutSessionInterface;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for the Log Out use case.
 */
class LogoutInteractorTest {

  private final List<String> calls = new ArrayList<>();

  private final LogoutSessionInterface session = () -> calls.add("clear session");
  private final LogoutOutputBoundary presenter = () -> calls.add("show logged out");

  @Test
  void logoutClearsSessionThenShowsSuccess() {
    new LogoutInteractor(session, presenter).execute();

    assertEquals(List.of("clear session", "show logged out"), calls);
  }

  @Test
  void loggingOutTwiceIsSafe() {
    final LogoutInteractor interactor = new LogoutInteractor(session, presenter);

    interactor.execute();
    interactor.execute();

    assertEquals(4, calls.size());
  }

  @Test
  void nullSessionIsRejected() {
    final NullPointerException error = assertThrows(NullPointerException.class,
        () -> new LogoutInteractor(null, presenter));
    assertEquals("Session cannot be null.", error.getMessage());
  }

  @Test
  void nullPresenterIsRejected() {
    final NullPointerException error = assertThrows(NullPointerException.class,
        () -> new LogoutInteractor(session, null));
    assertEquals("Presenter cannot be null.", error.getMessage());
  }
}
