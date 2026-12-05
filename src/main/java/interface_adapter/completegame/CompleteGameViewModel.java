package interface_adapter.completegame;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Objects;

/**
 * Stores completion display state and publishes its changes.
 */
public final class CompleteGameViewModel {
    /**
     * Identifies the completion screen in the application's view manager.
     */

    public static final String VIEW_NAME = "complete_game";
    /**
     * Manages listeners for completion-state changes.
     */

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);
    /**
     * Contains the current completion display values.
     */

    private CompleteGameState state = new CompleteGameState();

    /**
     * Returns the current completion display state.
     *
     * @return the current display state
     */
    public CompleteGameState getState() {
        return state;
    }

    /**
     * Updates the completion state and notifies listeners of changes.
     *
     * @param newState the new completion display state
     * @throws NullPointerException if newState is null
     */
    public void setState(CompleteGameState newState) {
        CompleteGameState oldState = state;
        state = Objects.requireNonNull(newState);
        support.firePropertyChange("state", oldState, state);
    }

    /**
     * Registers a listener for completion-state changes.
     *
     * @param listener receives property-change events
     */
    public void addPropertyChangeListener(
            PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    /**
     * Removes a previously registered listener.
     *
     * @param listener the listener to remove
     */
    public void removePropertyChangeListener(
            PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
}