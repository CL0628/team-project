package interfaceadapter.signup;

/**
 * Listens for changes to the SignupViewModel. The SignupView implements this so it
 * can update the screen whenever the sign up state changes.
 */
public interface SignupViewModelListener {

    /**
     * Called after the SignupViewModel's state has changed.
     */
    void stateChanged();
}