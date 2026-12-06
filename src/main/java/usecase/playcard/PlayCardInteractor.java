package usecase.playcard;

import entity.Game;
import entity.Player;
import entity.card.Card;
import entity.card.CardColor;
import java.util.ArrayList;
import java.util.List;
import usecase.ingame.CardPlayService;
import usecase.ingame.InGameSnapshot;
import usecase.ingame.PlayerSnapshot;

/**
 * The Play Card Interactor.
 * Handles card-play requests in the active game.
 * Validates the selection, delegates the play, and reports the result.
 */
public class PlayCardInteractor implements PlayCardInputBoundary {

    private final PlayCardDataAccessInterface gameDataAccessObject;
    private final PlayCardOutputBoundary playCardPresenter;
    private final CardPlayService cardPlayService;

    /**
     * Creates an interactor for the play-card use case.
     *
     * @param gameDataAccessObject the data access object used to load and save the active game
     * @param playCardOutputBoundary the output boundary that receives the result of the request
     * @param cardPlayService the service that plays the selected card and applies its effect
     */
    public PlayCardInteractor(PlayCardDataAccessInterface gameDataAccessObject,
                              PlayCardOutputBoundary playCardOutputBoundary,
                              CardPlayService cardPlayService) {
        this.gameDataAccessObject = gameDataAccessObject;
        this.playCardPresenter = playCardOutputBoundary;
        this.cardPlayService = cardPlayService;
    }


    /**
     * Checks the turn and card selection, then plays the card if the checks pass.
     * After a successful play, opens an UNO declaration window if needed, saves
     * the game, and sends the updated state to the presenter.
     *
     * @param playCardInputData the requesting player's ID, hand index, and chosen color
     *                          for a wild card
     * @throws IllegalArgumentException if a wild card is played without a chosen color
     * @throws IllegalStateException if the play is attempted after the game has finished
     */
    @Override
    public void execute(PlayCardInputData playCardInputData) {
        final int selectedCardIndex = playCardInputData.getSelectedCardIndex();
        final String playerId = playCardInputData.getPlayerid();  // perhaps we don't need this???
        final CardColor chosenColor = playCardInputData.getChosenColor();

        Game game = gameDataAccessObject.getCurrentGame();
        if (game == null) {
            playCardPresenter.prepareFailView("No active game.");
            return;
        }

        if (game.getPendingUnoPlayer() != null) {
            playCardPresenter.prepareFailView(
                    "Please declare UNO or wait for the five-second window to end.");
            return;
        }

        Player currentPlayer = game.getCurrentPlayer();
        List<Card> hand = currentPlayer.getHand();
        if (selectedCardIndex < 0 || selectedCardIndex >= hand.size()) {
            playCardPresenter.prepareFailView("Choose a card from your hand.");
            return;
        }
        Card selectedCard = hand.get(selectedCardIndex);

        if (!currentPlayer.getId().equals(playerId)) {
            playCardPresenter.prepareFailView("It is not this player's turn.");
            return;
        } else if (!game.canPlayCard(selectedCard)) {
            playCardPresenter.prepareFailView("That card cannot be played.");
            return;
        } else {  // player successfully plays the card
            // player discards their card from hand
            final Card discardedCard = selectedCard;
            // output data arguments
            final String effectMessage = cardPlayService.play(
                    game, selectedCardIndex, chosenColor);

            if (!game.isFinished()
                    && currentPlayer.getHand().size() == 1
                    && !currentPlayer.hasDeclaredUno()) {
                game.openUnoWindow(currentPlayer);
            }

            final String nexplayerid = game.getCurrentPlayer().getId();
            final List<Card> updatedHandCopy = new ArrayList<>(currentPlayer.getHand());
            final boolean gameFinished = game.isFinished();
            final String winnerId = game.getWinnerId();

            gameDataAccessObject.saveGame(game);

            final PlayCardOutputData playCardOutputData = new PlayCardOutputData(discardedCard,
                    updatedHandCopy, nexplayerid, game.getCurrentColor(), effectMessage,
                    gameFinished, winnerId, createSnapshot(game, playerId));

            playCardPresenter.prepareSuccessView(playCardOutputData);
        }
    }

    /**
     * Captures the game state from the local player's perspective, including their
     * hand and the opponents' hand sizes.
     *
     * @param game the game to capture
     * @param localPlayerId the ID of the player whose hand is visible
     * @return the game snapshot used to update the in-game view
     * @throws IllegalStateException if the local player is absent from the game
     */
    private InGameSnapshot createSnapshot(Game game, String localPlayerId) {
        final Player localPlayer = game.getPlayers().stream()
                .filter(player -> player.getId().equals(localPlayerId))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException("Local player is not in the active game."));
        final List<PlayerSnapshot> opponents = new ArrayList<>();
        for (Player player : game.getPlayers()) {
            if (!player.getId().equals(localPlayerId)) {
                opponents.add(new PlayerSnapshot(player.getId(), player.getHand().size(),
                        player.hasDeclaredUno()));
            }
        }

        return new InGameSnapshot(localPlayerId, game.getCurrentPlayer().getId(),
                localPlayer.getHand(), opponents, game.getTopDiscard(), game.getDrawPile().size(),
                game.getDirection(), localPlayer.getHand().size() == 1
                        && !localPlayer.hasDeclaredUno() && !game.isFinished(),
                game.isFinished(), game.getWinnerId(), game.getGameId(), game.getUnoWindowId(),
                game.getCurrentColor());
    }
}
