package interface_adapter.logout;

import interface_adapter.ViewManagerModel;
import interface_adapter.completegame.CompleteGameState;
import interface_adapter.completegame.CompleteGameViewModel;
import interface_adapter.lobby.LobbyState;
import interface_adapter.lobby.LobbyViewModel;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.viewplayerstats.ViewPlayerStatsState;
import interface_adapter.viewplayerstats.ViewPlayerStatsViewModel;
import use_case.logout.LogoutOutputBoundary;

import java.util.Objects;

/**
 * Resets player-specific display state and shows the login screen
 * after logout completes.
 */
public final class LogoutPresenter implements LogoutOutputBoundary {

    /** Controls which screen is displayed. */
    private final ViewManagerModel viewManagerModel;

    /** Stores the login form's display state. */
    private final LoginViewModel loginViewModel;

    /** Stores the username displayed in the lobby. */
    private final LobbyViewModel lobbyViewModel;

    /** Stores the displayed player statistics. */
    private final ViewPlayerStatsViewModel statsViewModel;

    /** Stores the displayed game result. */
    private final CompleteGameViewModel completeGameViewModel;

    /**
     * Creates the presenter using the application's shared view models.
     *
     * @param viewManagerModel controls screen navigation
     * @param loginViewModel stores the login form state
     * @param lobbyViewModel stores the lobby state
     * @param statsViewModel stores displayed player statistics
     * @param completeGameViewModel stores the displayed game result
     */
    public LogoutPresenter(
            ViewManagerModel viewManagerModel,
            LoginViewModel loginViewModel,
            LobbyViewModel lobbyViewModel,
            ViewPlayerStatsViewModel statsViewModel,
            CompleteGameViewModel completeGameViewModel) {
        this.viewManagerModel = Objects.requireNonNull(viewManagerModel);
        this.loginViewModel = Objects.requireNonNull(loginViewModel);
        this.lobbyViewModel = Objects.requireNonNull(lobbyViewModel);
        this.statsViewModel = Objects.requireNonNull(statsViewModel);
        this.completeGameViewModel =
                Objects.requireNonNull(completeGameViewModel);
    }

    /**
     * Clears player-specific display values and shows the login screen.
     */
    @Override
    public void prepareSuccessView() {
        loginViewModel.setState(new LoginState());
        lobbyViewModel.setState(new LobbyState());
        statsViewModel.setStats(new ViewPlayerStatsState());
        completeGameViewModel.setState(new CompleteGameState());

        loginViewModel.notifyStateChanged();
        lobbyViewModel.notifyStateChanged();

        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}