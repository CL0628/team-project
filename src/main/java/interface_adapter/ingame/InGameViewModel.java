package interface_adapter.ingame;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores the in-game view state and notifies listeners of changes.
 */
public class InGameViewModel {

    private final List<InGameViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "in game";

    private InGameState state = new InGameState();

    public InGameState getState() {
        return this.state;
    }

    public void setState(InGameState state) {
        this.state = state;
    }

    /**
     * Registers a listener for changes to the in-game state.
     *
     * @param listener the listener to register
     */
    public void addListener(InGameViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the in-game state has changed.
     */
    public void notifyStateChanged() {
        for (InGameViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

}