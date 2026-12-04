package use_case.botturns;

import entity.Game;
import entity.BotPlayer;
import entity.card.Card;
import entity.card.CardColor;
import entity.card.WildCard;

import use_case.ingame.CardPlayService;

import java.util.ArrayList;
import java.util.List;

/**
 * Resolves bot turns until a human can act or the game ends.
 */
public class BotTurnsInteractor implements BotTurnsInputBoundary {

    private final CardPlayService cardPlayService;

    public BotTurnsInteractor(CardPlayService cardPlayService) {
        this.cardPlayService = cardPlayService;
    }

    /**
     * Executes consecutive bot turns.
     *
     * @param game the current game
     */
    @Override
    public void execute(Game game) {
        if (game == null || game.isFinished()) {
            return;
        }

        if (game.getPendingUnoPlayer() != null) {
            return;
        }

        while (!game.isFinished()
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
                final int pendingCount = game.getPendingDrawFourCount();
                final int drawCount = pendingCount > 0 ? pendingCount : 1;

                game.drawCardsForCurrentPlayer(drawCount);
                game.clearPendingDrawFour();
                game.advanceTurn();
                continue;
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
        }
    }
}
