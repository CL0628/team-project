package app;

import interface_adapter.viewplayerstats.ViewPlayerStatsController;
import interface_adapter.viewplayerstats.ViewPlayerStatsPresenter;
import interface_adapter.viewplayerstats.ViewPlayerStatsViewModel;

import use_case.viewplayerstats.ViewPlayerStatsDataAccessInterface;
import use_case.viewplayerstats.ViewPlayerStatsInteractor;
import use_case.viewplayerstats.ViewPlayerStatsSessionInterface;

import view.ViewPlayerStatsView;

/**
 * Assembles the components required by the player statistics screen.
 */
public final class ViewPlayerStatsFactory {

    private ViewPlayerStatsFactory() {
        // This class is used through its static create method.
    }

    /**
     * Creates a statistics screen with a new view model.
     *
     * @param dataAccess provides stored player statistics
     * @param session provides the current player's identity
     * @return the assembled statistics screen
     */
    public static ViewPlayerStatsView create(
            ViewPlayerStatsDataAccessInterface dataAccess,
            ViewPlayerStatsSessionInterface session) {
        return create(
                dataAccess,
                session,
                new ViewPlayerStatsViewModel());
    }

    /**
     * Creates a statistics screen using a shared view model.
     *
     * @param dataAccess provides stored player statistics
     * @param session provides the current player's identity
     * @param viewModel the shared statistics view model
     * @return the assembled statistics screen
     */
    public static ViewPlayerStatsView create(
            ViewPlayerStatsDataAccessInterface dataAccess,
            ViewPlayerStatsSessionInterface session,
            ViewPlayerStatsViewModel viewModel) {

        final ViewPlayerStatsPresenter presenter =
                new ViewPlayerStatsPresenter(viewModel);

        final ViewPlayerStatsInteractor interactor =
                new ViewPlayerStatsInteractor(
                        dataAccess,
                        session,
                        presenter);

        final ViewPlayerStatsController controller =
                new ViewPlayerStatsController(interactor);

        return new ViewPlayerStatsView(viewModel, controller);
    }
}