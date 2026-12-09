package interfaceadapterTests;

import interfaceadapter.leaderboard.LeaderboardController;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import usecase.leaderboard.LeaderboardInputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests that the Leaderboard controller runs the use case on the given executor.
 */
class LeaderboardControllerTest {

  @Test
  void executeHandsWorkToTheExecutorInsteadOfRunningItDirectly() {
    final List<Runnable> queued = new ArrayList<>();
    final List<LeaderboardInputData> inputs = new ArrayList<>();
    final LeaderboardController controller = new LeaderboardController(inputs::add, queued::add);

    controller.execute();

    assertEquals(1, queued.size());
    assertTrue(inputs.isEmpty(), "The interactor should only run when the executor runs the task");

    queued.get(0).run();

    assertEquals(1, inputs.size());
  }

  @Test
  void requestsTheTopNinePlayers() {
    final List<LeaderboardInputData> inputs = new ArrayList<>();
    final LeaderboardController controller = new LeaderboardController(inputs::add, Runnable::run);

    controller.execute();

    assertEquals(LeaderboardController.TOP_COUNT, inputs.get(0).getCount());
    assertEquals(9, LeaderboardController.TOP_COUNT);
  }

  @Test
  void rejectsMissingDependencies() {
    assertThrows(NullPointerException.class, () -> new LeaderboardController(null, Runnable::run));
    assertThrows(NullPointerException.class, () -> new LeaderboardController(input -> { }, null));
  }
}
