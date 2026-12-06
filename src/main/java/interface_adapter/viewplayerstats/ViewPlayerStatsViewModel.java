package interface_adapter.viewplayerstats;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Objects;


/**
 * Stores the statistics page's display state and reports changes to the view.
 */
public final class ViewPlayerStatsViewModel {

    /**
     * Identifies the statistics screen in the application's view manager.
     */
    public static final String VIEW_NAME = "player_stats";

    /**
     * Manages listeners for display-state changes.
     */
    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    /**
     * Contains the current statistics display values.
     */
    private ViewPlayerStatsState stats =
            new ViewPlayerStatsState();

    /**
     * Returns the current statistics display state.
     *
     * @return the current display state
     */
    public ViewPlayerStatsState getStats() {
        return stats;
    }

    /**
     * Updates the display state and notifies listeners of changes.
     *
     * @param newState the new statistics display state
     * @throws NullPointerException if newState is null
     */
    public void setStats(ViewPlayerStatsState newState) {
        ViewPlayerStatsState oldState = stats;
        stats = Objects.requireNonNull(newState);

        support.firePropertyChange("state", oldState, stats);
    }

    /**
     * Registers a listener for display-state changes.
     *
     * @param listener receives property-change events
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    /**
     * Removes a previously registered listener.
     *
     * @param listener the listener to remove
     */
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
}
