package use_case.logout;

import java.util.Objects;

/**
 * Logs out the current player and reports completion.
 */
public final class LogoutInteractor implements LogoutInputBoundary {

    /** Provides access to the current login session. */
    private final LogoutSessionInterface session;

    /** Receives the result of the logout operation. */
    private final LogoutOutputBoundary presenter;

    /**
     * Creates the Logout interactor.
     *
     * @param session provides the operation for clearing login identity
     * @param presenter handles the interface after logout
     */
    public LogoutInteractor(
            LogoutSessionInterface session,
            LogoutOutputBoundary presenter) {
        this.session = Objects.requireNonNull(
                session, "Session cannot be null.");
        this.presenter = Objects.requireNonNull(
                presenter, "Presenter cannot be null.");
    }

    /**
     * Clears the login identity, then reports successful logout.
     */
    @Override
    public void execute() {
        session.clearCurrentPlayerId();
        presenter.prepareSuccessView();
    }
}