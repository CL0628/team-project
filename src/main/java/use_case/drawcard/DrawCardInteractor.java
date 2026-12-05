package use_case.drawcard;

import entity.Game;
import entity.Player;
import entity.card.Card;
import java.util.ArrayList;
import java.util.List;
import use_case.ingame.InGameSnapshot;
import use_case.ingame.PlayerSnapshot;
import use_case.botturns.BotTurnsInputBoundary;

/**
 * Handles requests to draw one card and end the player's turn.
 */
public class DrawCardInteractor implements DrawCardInputBoundary {
    private final DrawCardDataAccessInterface gameDataAccessObject;
    private final DrawCardOutputBoundary drawCardPresenter;
    private final BotTurnsInputBoundary botTurns;

    /**
     * Creates the Draw Card interactor.
     *
     * @param gameDataAccessObject provides access to the active game
     * @param drawCardPresenter    presents the result of the draw
     */
    public DrawCardInteractor(
            DrawCardDataAccessInterface gameDataAccessObject,
            DrawCardOutputBoundary drawCardPresenter,
            BotTurnsInputBoundary botTurns) {
        this.gameDataAccessObject = gameDataAccessObject;
        this.drawCardPresenter = drawCardPresenter;
        this.botTurns = botTurns;
    }

    /**
     * Executes a request to draw one card.
     *
     * @param inputData identifies the player requesting to draw
     */
    @Override
    public void execute(DrawCardInputData inputData) {
        final Game game = gameDataAccessObject.getCurrentGame();

        if (game == null) {
            drawCardPresenter.prepareFailView("No active game.");
            return;
        }

        if (game.isFinished()) {
            drawCardPresenter.prepareFailView("The game has already finished.");
            return;
        }

        if (game.getPendingUnoPlayer() != null) {
            drawCardPresenter.prepareFailView(
                    "Please declare UNO or wait for the five-second window to end.");
            return;
        }

        final Player currentPlayer = game.getCurrentPlayer();

        if (!currentPlayer.getId().equals(inputData.getPlayerId())) {
            drawCardPresenter.prepareFailView("It is not this player's turn.");
            return;
        }

        try {
            final int pendingCount = game.getPendingDrawCount();
            final int drawCount = pendingCount > 0 ? pendingCount : 1;

            game.drawCardsForCurrentPlayer(drawCount);
            game.clearPendingDraw();
        } catch (IllegalStateException exception) {
            drawCardPresenter.prepareFailView(exception.getMessage());
            return;
        }

        game.advanceTurn();
        botTurns.execute(game);
        gameDataAccessObject.saveGame(game);

        final List<Card> updatedHand = currentPlayer.getHand();
        final Card drawnCard = updatedHand.get(updatedHand.size() - 1);

        final InGameSnapshot snapshot = createSnapshot(game, currentPlayer);
        final DrawCardOutputData outputData =
                new DrawCardOutputData(drawnCard, snapshot);

        drawCardPresenter.prepareSuccessView(outputData);
    }

    /**
     * Creates the table state shown to the local player.
     *
     * @param game        the updated game
     * @param localPlayer the player who requested the draw
     * @return the table snapshot after drawing
     */
    private InGameSnapshot createSnapshot(Game game, Player localPlayer) {
        final List<PlayerSnapshot> opponents = new ArrayList<>();

        for (Player player : game.getPlayers()) {
            if (!player.getId().equals(localPlayer.getId())) {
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
