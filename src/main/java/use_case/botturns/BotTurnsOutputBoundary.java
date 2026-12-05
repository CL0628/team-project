package use_case.botturns;

import use_case.ingame.InGameSnapshot;

public interface BotTurnsOutputBoundary {
    /**
     * Presents the result of a single bot turn.
     */

    void prepareSuccessView(InGameSnapshot snapshot,
                                String message);

    void prepareFailView(String message);

}
