package use_case.completegame;

import entity.Game;
import entity.playerData;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Records a finished game's result for the logged-in player.
 */
public final class CompleteGameInteractor
        implements CompleteGameInputBoundary {

    /**
     * Provides access to the currently active game.
     */
    private final CompleteGameDataAccessInterface gameDataAccess;

    /**
     * Loads and saves the player's account data.
     */
    private final CompleteGamePlayerDataAccessInterface playerDataAccess;

    /**
     * Provides the currently logged-in player's identity.
     */
    private final CompleteGameSessionInterface session;

    /**
     * Receives completion results and failure messages.
     */
    private final CompleteGameOutputBoundary presenter;

    /**
     * Stores game IDs successfully recorded by this interactor instance.
     */
    private final Set<String> completedGameIds = new HashSet<>();

    /**
     * Creates the use case with its required interfaces.
     *
     * @param gameDataAccess   provides the current game
     * @param playerDataAccess reads and saves player accounts
     * @param session          provides the current login identity
     * @param presenter        receives completion results and errors
     * @throws NullPointerException if any dependency is null
     */
    public CompleteGameInteractor(
            CompleteGameDataAccessInterface gameDataAccess,
            CompleteGamePlayerDataAccessInterface playerDataAccess,
            CompleteGameSessionInterface session,
            CompleteGameOutputBoundary presenter) {

        this.gameDataAccess = Objects.requireNonNull(gameDataAccess);
        this.playerDataAccess = Objects.requireNonNull(playerDataAccess);
        this.session = Objects.requireNonNull(session);
        this.presenter = Objects.requireNonNull(presenter);
    }

    /**
     * Validates the current game and records its result for the logged-in player.
     *
     * <p>Successful saves are tracked by game ID to prevent duplicate counting.
     * A failed save restores the previous counters so the operation can be retried.
     */
    @Override
    public void execute() {
        Game game = gameDataAccess.getCurrentGame();

        if (game == null) {
            presenter.prepareFailView("No active game.");
            return;
        }

        if (!game.isFinished()) {
            presenter.prepareFailView("The game has not finished yet.");
            return;
        }

        String playerId = session.getCurrentPlayerId();

        if (playerId == null || playerId.isBlank()) {
            presenter.prepareFailView(
                    "Please log in before recording a result.");
            return;
        }

        boolean participated = game.getPlayers().stream()
                .anyMatch(player -> playerId.equals(player.getId()));

        if (!participated) {
            presenter.prepareFailView(
                    "The logged-in player is not in this game.");
            return;
        }

        playerData account = playerDataAccess.getPlayerData(playerId);

        if (account == null) {
            presenter.prepareFailView("Player account was not found.");
            return;
        }

        String gameId = game.getGameId();
        String winnerId = game.getWinnerId();
        boolean playerWon = playerId.equals(winnerId);

        CompleteGameOutputData output = new CompleteGameOutputData(
                gameId, winnerId, playerWon);

        if (completedGameIds.contains(gameId)) {
            presenter.prepareSuccessView(output);
            return;
        }

        int previousGamesPlayed = account.getGamesPlayed();
        int previousGameWin = account.getGameWin();

        try {
            account.setGamesPlayed(previousGamesPlayed + 1);
            account.setGameWin(previousGameWin + (playerWon ? 1 : 0));

            playerDataAccess.save(account);
        } catch (IllegalStateException exception) {
            account.setGamesPlayed(previousGamesPlayed);
            account.setGameWin(previousGameWin);

            presenter.prepareFailView(
                    "Could not save the game result. Please try again.");
            return;
        }

        completedGameIds.add(gameId);
        presenter.prepareSuccessView(output);
    }
}