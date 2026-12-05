package use_case.playcard;

import entity.Game;
import entity.Player;
import entity.card.*;
import use_case.ingame.InGameSnapshot;
import use_case.ingame.PlayerSnapshot;
import use_case.ingame.CardPlayService;
import use_case.botturns.BotTurnsInputBoundary;

import java.util.ArrayList;
import java.util.List;

public class PlayCardInteractor implements PlayCardInputBoundary {

    private final PlayCardDataAccessInterface gameDataAccessObject;
    private final PlayCardOutputBoundary playCardPresenter;
    private final CardPlayService cardPlayService;
    private final BotTurnsInputBoundary botTurns;

    public PlayCardInteractor(PlayCardDataAccessInterface gameDataAccessObject,
                              PlayCardOutputBoundary playCardOutputBoundary,
                              CardPlayService cardPlayService,
                              BotTurnsInputBoundary botTurns) {
        this.gameDataAccessObject = gameDataAccessObject;
        this.playCardPresenter = playCardOutputBoundary;
        this.cardPlayService = cardPlayService;
        this.botTurns = botTurns;
    }


    @Override
    public void execute(PlayCardInputData playCardInputData) {
        String playerId = playCardInputData.getPlayerID();  // perhaps we don't need this???
        int selectedCardIndex = playCardInputData.getSelectedCardIndex();
        CardColor chosenColor = playCardInputData.getChosenColor();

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
        } else {  // player succesfully plays the card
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

            botTurns.execute(game);

            final String nexplayerID = game.getCurrentPlayer().getId();
            final List<Card> updatedHandCopy = new ArrayList<>(currentPlayer.getHand());
            final boolean gameFinished = game.isFinished();
            final String winnerID = game.getWinnerId();

            gameDataAccessObject.saveGame(game);

            final PlayCardOutputData playCardOutputData = new PlayCardOutputData(discardedCard,
                    updatedHandCopy, nexplayerID, game.getCurrentColor(), effectMessage,
                    gameFinished, winnerID, createSnapshot(game, playerId));

            playCardPresenter.prepareSuccessView(playCardOutputData);
        }
    }

    private InGameSnapshot createSnapshot(Game game, String localPlayerId) {
        final Player localPlayer = game.getPlayers().stream()
                .filter(player -> player.getId().equals(localPlayerId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Local player is not in the active game."));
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
                game.isFinished(), game.getWinnerId(), game.getGameId(), game.getUnoWindowId(), game.getCurrentColor());
    }
}
