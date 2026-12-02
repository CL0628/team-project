package use_case.declareUno;

import entity.Game;
import entity.Player;
import use_case.ingame.InGameSnapshot;
import use_case.ingame.PlayerSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles a player's request to declare UNO.
 */
public class DeclareUnoInteractor implements DeclareUnoInputBoundary {

    private final DeclareUnoDataAccessInterface gameDataAccessObject;
    private final DeclareUnoOutputBoundary presenter;

    /**
     * Creates the Declare UNO interactor.
     *
     * @param gameDataAccessObject provides access to the current game
     * @param presenter presents the result
     */
    public DeclareUnoInteractor(
            DeclareUnoDataAccessInterface gameDataAccessObject,
            DeclareUnoOutputBoundary presenter) {
        this.gameDataAccessObject = gameDataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(DeclareUnoInputData inputData) {

        final Game game = gameDataAccessObject.getCurrentGame();

        if (game == null) {
            presenter.prepareFailView("No active game.");
            return;
        }

        if (game.isFinished()) {
            presenter.prepareFailView("The game has already finished.");
            return;
        }

        final Player player = game.getCurrentPlayer();

        if (inputData == null
                || !player.getId().equals(inputData.getPlayerID())) {
            presenter.prepareFailView("It is not this player's turn.");
            return;
        }

        if (player.getHand().size() != 1) {
            presenter.prepareFailView(
                    "You can only declare UNO with exactly one card.");
            return;
        }

        if (player.hasDeclaredUno()) {
            presenter.prepareFailView("You have already declared UNO.");
            return;
        }

        player.declareUno();
        gameDataAccessObject.saveGame(game);

        final DeclareUnoOutputData outputData =
                new DeclareUnoOutputData(createSnapshot(game, player));
        presenter.prepareSuccessView(outputData);
    }

    /**
     * Creates the table state after declaring UNO.
     */
    private InGameSnapshot createSnapshot(Game game, Player localPlayer) {
        final List<PlayerSnapshot> opponents = new ArrayList<>();

        for (Player player : game.getPlayers()) {
            if (player != localPlayer) {
                opponents.add(new PlayerSnapshot(
                        player.getId(),
                        player.getHand().size(),
                        player.hasDeclaredUno()));
            }
        }

        return new InGameSnapshot(
                localPlayer.getId(),
                game.getCurrentPlayer().getId(),
                localPlayer.getHand(),
                opponents,
                game.getTopDiscard(),
                game.getDrawPile().size(),
                game.getDirection(),
                false,
                game.isFinished(),
                game.getWinnerId());
    }
}
