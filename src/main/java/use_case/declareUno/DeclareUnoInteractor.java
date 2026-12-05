package use_case.declareUno;

import entity.Game;
import entity.Player;
import use_case.ingame.InGameSnapshot;
import use_case.ingame.PlayerSnapshot;
import use_case.botturns.BotTurnsInputBoundary;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles a player's request to declare UNO.
 */
public class DeclareUnoInteractor implements DeclareUnoInputBoundary {

    private final DeclareUnoDataAccessInterface gameDataAccessObject;
    private final DeclareUnoOutputBoundary presenter;
    private final BotTurnsInputBoundary botTurns;

    /**
     * Creates the Declare UNO interactor.
     *
     * @param gameDataAccessObject provides access to the current game
     * @param presenter presents the result
     */
    public DeclareUnoInteractor(
            DeclareUnoDataAccessInterface gameDataAccessObject,
            DeclareUnoOutputBoundary presenter,
            BotTurnsInputBoundary botTurns ) {
        this.gameDataAccessObject = gameDataAccessObject;
        this.presenter = presenter;
        this.botTurns = botTurns;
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

        final Player pendingPlayer = game.getPendingUnoPlayer();
        final Player player = pendingPlayer != null
                ? pendingPlayer
                : game.getCurrentPlayer();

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

        if (game.getPendingUnoPlayer() == player) {
            game.closeUnoWindow();
        }

        botTurns.execute(game);
        botTurns.execute(game);
        gameDataAccessObject.saveGame(game);

        final DeclareUnoOutputData outputData =
                new DeclareUnoOutputData(createSnapshot(game, player));
        presenter.prepareSuccessView(outputData);
    }

    @Override
    public void handleTimeout(UnoTimeoutInputData inputData) {
        final Game game = gameDataAccessObject.getCurrentGame();

        if (game == null || game.isFinished() || inputData == null) {
            return;
        }

        if (!game.getGameId().equals(inputData.getGameId())
                || game.getUnoWindowId() == null
                || !game.getUnoWindowId().equals(inputData.getWindowId())) {
            return;
        }

        final Player player = game.getPendingUnoPlayer();

        if (player == null
                || !player.getId().equals(inputData.getPlayerId())) {
            return;
        }

        final boolean penaltyApplied;

        try {
            penaltyApplied = game.applyPendingUnoPenalty();
        }
        catch (IllegalStateException exception) {
            presenter.prepareFailView(exception.getMessage());
            return;
        }

        botTurns.execute(game);
        gameDataAccessObject.saveGame(game);

        if (penaltyApplied) {
            presenter.prepareTimeoutView(
                    new DeclareUnoOutputData(createSnapshot(game, player)));
        }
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
                game.getWinnerId(),
                game.getGameId(),
                game.getUnoWindowId(),
                game.getCurrentColor());
    }
}
