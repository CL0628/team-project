package interfaceadapter.signup;

import usecase.signup.SignupInputBoundary;
import usecase.signup.SignupInputData;

/**
 * Controller for the Sign Up use case. Turns what the user typed on the sign-up
 * screen into input data and passes it to the interactor.
 */
public class SignupController {

    private final SignupInputBoundary signupInteractor;

    /**
     * Creates the controller.
     *
     * @param signupInteractor the Sign Up use case to call
     */
    public SignupController(SignupInputBoundary signupInteractor) {
        this.signupInteractor = signupInteractor;
    }

    /**
     * Asks the use case to create a new account.
     *
     * @param username       the username the user typed
     * @param password       the password the user typed
     * @param repeatPassword the password typed a second time, to confirm it
     */
    public void execute(String username, String password, String repeatPassword) {
        signupInteractor.execute(new SignupInputData(username, password, repeatPassword));
    }

    /**
     * Asks the use case to switch to the login screen.
     */
    public void switchToLoginView() {
        signupInteractor.switchToLoginView();
    }
}