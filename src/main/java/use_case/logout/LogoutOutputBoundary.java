package use_case.logout;

/**
 * Defines how the Logout use case reports completion.
 */
public interface LogoutOutputBoundary {

    /**
     * Prepares the interface for a logged-out user.
     */
    void prepareSuccessView();
}