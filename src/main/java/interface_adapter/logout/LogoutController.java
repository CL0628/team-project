package interface_adapter.logout;

import java.util.Objects;
import use_case.logout.LogoutInputBoundary;

/**
 * Receives logout requests from the view.
 */
public final class LogoutController {

    /** The input boundary of the Logout use case. */
    private final LogoutInputBoundary logoutInteractor;

    /**
     * Creates the controller.
     *
     * @param logoutInteractor handles the logout operation
     */
    public LogoutController(LogoutInputBoundary logoutInteractor) {
        this.logoutInteractor = Objects.requireNonNull(
                logoutInteractor, "Logout interactor cannot be null.");
    }

    /**
     * Sends a logout request to the use case.
     */
    public void execute() {
        logoutInteractor.execute();
    }
}