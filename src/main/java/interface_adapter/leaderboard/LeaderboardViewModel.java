package interface_adapter.leaderboard;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Objects;

/**
 * Holds the leaderboard screen's state and tells the view when it changes.
 */
public final class LeaderboardViewModel {

    public static final String VIEW_NAME = "interface_adapter/leaderboard";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private LeaderboardState state = LeaderboardState.empty();

    public LeaderboardState getState() {
        return state;
    }

    /**
     * Replaces the state and notifies listeners.
     *
     * @param newState the new state
     */
    public void setState(LeaderboardState newState) {
        final LeaderboardState oldState = state;
        state = Objects.requireNonNull(newState);
        support.firePropertyChange("state", oldState, state);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
}
