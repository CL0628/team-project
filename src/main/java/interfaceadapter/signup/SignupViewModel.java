package interfaceadapter.signup;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the sign up screen. Holds the SignupState and tells the
 * SignupView when it changes.
 */
public class SignupViewModel {

    /** The name the sign up screen is registered under in the ViewManager. */
    public static final String VIEW_NAME = "sign up";

    private final List<SignupViewModelListener> listeners = new ArrayList<>();
    private SignupState state = new SignupState();

    /**
     * Returns the current state of the sign up screen.
     *
     * @return the current state
     */
    public SignupState getState() {
        return state;
    }

    /**
     * Replaces the state of the sign up screen. Call notifyStateChanged() afterwards
     * so the view updates.
     *
     * @param state the new state
     */
    public void setState(SignupState state) {
        this.state = state;
    }

    /**
     * Registers a listener, usually the SignupView, to be told when the state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(SignupViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Tells every registered listener that the state has changed.
     */
    public void notifyStateChanged() {
        for (SignupViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}