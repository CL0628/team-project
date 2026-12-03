package interface_adapter.completegame;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Objects;

/**
 * Stores completion display state and publishes its changes.
 */
public final class CompleteGameViewModel {

    public static final String VIEW_NAME = "complete_game";

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    private CompleteGameState state = new CompleteGameState();

    public CompleteGameState getState() {
        return state;
    }

    public void setState(CompleteGameState newState) {
        CompleteGameState oldState = state;
        state = Objects.requireNonNull(newState);
        support.firePropertyChange("state", oldState, state);
    }

    public void addPropertyChangeListener(
            PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(
            PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
}