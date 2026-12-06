package use_case.botturns;

import entity.BotPlayer;
import entity.Game;
import entity.Player;
import entity.card.Card;
import entity.card.CardColor;
import entity.card.WildCard;
import java.util.ArrayList;
import java.util.List;
import use_case.ingame.CardPlayService;
import use_case.ingame.InGameSnapshot;
import use_case.ingame.PlayerSnapshot;


/**
 * Executes one bot turn and presents the updated game state.
 */
public class BotTurnsInteractor implements BotTurnsInputBoundary {

    private final CardPlayService cardPlayService;
    private final BotTurnsDataAccessInterface gameDataAccessObject;
    private final BotTurnsOutputBoundary presenter;

    /**
     * Creates the bot turns interactor.
     *
     * @param gameDataAccessObject the data access object for the current game
     * @param presenter the presenter for bot turn results
     * @param cardPlayService the service that plays cards and applies effects
     */
    public BotTurnsInteractor(BotTurnsDataAccessInterface gameDataAccessObject,
                              BotTurnsOutputBoundary presenter,
                              CardPlayService cardPlayService) {
        this.gameDataAccessObject = gameDataAccessObject;
        this.presenter = presenter;
        this.cardPlayService = cardPlayService;
    }


    @Override
    public void execute(BotTurnsInputData inputData) {
        if (inputData == null) {
            return;
        }

        final Game game = gameDataAccessObject.getCurrentGame();

        if (game == null || game.isFinished()) {
            return;
        }

        if (game.getPendingUnoPlayer() != null) {
            return;
        }

        if (!game.getGameId().equals(inputData.getGameId())
                || !game.getCurrentPlayer().getId()
                .equals(inputData.getExpectedPlayerId())) {
            return;
        }

        if (!game.isFinished()
                && game.getPendingUnoPlayer() == null
                && game.getCurrentPlayer() instanceof BotPlayer) {

            final BotPlayer bot = (BotPlayer) game.getCurrentPlayer();

            final List<Card> hand = bot.getHand();
            final List<Card> playableCards = new ArrayList<>();

            for (Card card : hand) {
                if (game.canPlayCard(card)) {
                    playableCards.add(card);
                }
            }

            if (playableCards.isEmpty()) {
                final int pendingCount = game.getPendingDrawCount();
                final int drawCount = pendingCount > 0 ? pendingCount : 1;

                game.drawCardsForCurrentPlayer(drawCount);
                game.clearPendingDraw();
                game.advanceTurn();
                gameDataAccessObject.saveGame(game);
                presenter.prepareSuccessView(
                        createSnapshot(game, inputData.getLocalPlayerId()),
                        bot.getId() + " drew " + drawCount + " cards.");
                return;
            }

            final Card selectedCard = bot.chooseCard(playableCards);
            final int selectedCardIndex = hand.indexOf(selectedCard);

            CardColor chosenColor = null;
            if (selectedCard instanceof WildCard) {
                chosenColor = bot.chooseColour();
            }
            cardPlayService.play(game, selectedCardIndex, chosenColor);

            if (bot.getHand().size() == 1) {
                bot.declareUno();
            }
            gameDataAccessObject.saveGame(game);
            presenter.prepareSuccessView(
                    createSnapshot(game, inputData.getLocalPlayerId()),
                    bot.getId() + " played a card.");
        }
    }

    private InGameSnapshot createSnapshot(
            Game game, String localPlayerId) {

        final Player localPlayer = game.getPlayers().stream()
                .filter(player -> player.getId().equals(localPlayerId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Local player is not in the active game."));

        final List<PlayerSnapshot> opponents = new ArrayList<>();

        for (Player player : game.getPlayers()) {
            if (!player.getId().equals(localPlayerId)) {
                opponents.add(new PlayerSnapshot(
                        player.getId(),
                        player.getHand().size(),
                        player.hasDeclaredUno()));
            }
        }

        return new InGameSnapshot(
                localPlayerId, game.getCurrentPlayer().getId(),
                localPlayer.getHand(), opponents,
                game.getTopDiscard(), game.getDrawPile().size(),
                game.getDirection(),
                game.getPendingUnoPlayer() == localPlayer,
                game.isFinished(), game.getWinnerId(),
                game.getGameId(), game.getUnoWindowId(),
                game.getCurrentColor());
    }
}
