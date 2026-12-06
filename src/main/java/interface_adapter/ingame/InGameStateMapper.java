package interface_adapter.ingame;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import use_case.ingame.InGameSnapshot;
import use_case.ingame.PlayerSnapshot;



/** Converts use-case table output into state owned by the in-game view model. */
public final class InGameStateMapper {
    /**
     * Converts a game snapshot into the state displayed by the view.
     *
     * @param snapshot the game snapshot to convert
     * @param statusMessage the message to display, or null for an empty message
     * @return the updated in-game state
     * @throws NullPointerException if the snapshot is null
     */
    public InGameState map(InGameSnapshot snapshot, String statusMessage) {
        Objects.requireNonNull(snapshot, "snapshot must not be null");

        final List<PlayerViewModel> opponents = new ArrayList<>();
        for (PlayerSnapshot opponent : snapshot.getOpponents()) {
            opponents.add(new PlayerViewModel(opponent.getPlayerId(), opponent.getHandSize(),
                    opponent.isUnoDeclared()));
        }

        final InGameState state = new InGameState();
        state.setGameId(snapshot.getGameId());
        state.setUnoWindowId(snapshot.getUnoWindowId());
        state.setLocalPlayerId(snapshot.getLocalPlayerId());
        state.setActivePlayerId(snapshot.getActivePlayerId());
        state.setCurrentPlayerHand(snapshot.getLocalPlayerHand());
        state.setOtherPlayers(opponents);
        state.setTopDiscardCard(snapshot.getTopDiscardCard());
        state.setCurrentColor(snapshot.getCurrentColor());
        state.setDrawPileCount(snapshot.getDrawPileCount());
        state.setCurrentDirection(snapshot.getCurrentDirection());
        state.setDeclareUnoVisible(snapshot.isDeclareUnoVisible());
        state.setGameFinished(snapshot.isGameFinished());
        state.setWinnerId(snapshot.getWinnerId());
        state.setStatusMessage(statusMessage == null ? "" : statusMessage);
        return state;
    }
}
