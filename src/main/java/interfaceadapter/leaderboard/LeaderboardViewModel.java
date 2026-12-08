package interfaceadapter.leaderboard;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Objects;

/**
 * Holds the leaderboard screen's state and tells the view when it changes.
 */
public final class LeaderboardViewModel {

    /** The name the ViewManager uses to show the leaderboard screen. */
    public static final String VIEW_NAME = "leaderboard";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private LeaderboardState state = LeaderboardState.empty();

    /**
     * Returns the state the leaderboard screen should show.
     *
     * @return the current state; never null
     */
    public LeaderboardState getState() {
        return state;
    }

    /**
     * Replaces the state and notifies listeners.
     *
     * @param newState the new state; must not be null
     * @throws NullPointerException if newState is null
     */
    public void setState(LeaderboardState newState) {
        final LeaderboardState oldState = state;
        state = Objects.requireNonNull(newState);
        support.firePropertyChange("state", oldState, state);
    }

    /**
     * Registers a listener to be told when the state changes, under the property name "state".
     *
     * @param listener the listener to add, usually the leaderboard view
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    /**
     * Stops a listener from being told about state changes.
     *
     * @param listener the listener to remove
     */
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
}