package use_case.ingame;

import entity.Game;
import entity.card.CardColor;
import entity.Player;
import entity.card.Card;
import entity.card.WildCard;
import entity.card.SkipCard;
import entity.card.ReverseCard;
import entity.card.DrawTwoCard;
import entity.card.WildDrawFourCard;

/**
 * Handles card plays shared by human players and bots.
 */
public class CardPlayService {

    /**
     * Plays a card and applies its effects.
     *
     * @param game the current game
     * @param cardIndex the card's index in the current player's hand
     * @param chosenColor the chosen colour for a wild card
     * @return a description of the card's effect, or null
     */
    public String play(Game game, int cardIndex,
                       CardColor chosenColor) {

        if (game.isFinished()) {
            throw new IllegalStateException(
                    "The game has already finished.");
        }

        final Player player = game.getCurrentPlayer();
        final Card selectedCard = player.getHand().get(cardIndex);

        if (!game.canPlayCard(selectedCard)) {
            throw new IllegalArgumentException(
                    "That card cannot be played.");
        }

        if (selectedCard instanceof WildCard && chosenColor == null) {
            throw new IllegalArgumentException(
                    "Choose a colour for the wild card.");
        }

        final Card discardedCard = player.playCard(cardIndex);

        game.addToDiscardPile(discardedCard);

        String effectMessage = null;

        if (discardedCard instanceof SkipCard) {
            effectMessage = "Skipped " + game.getNextPlayer().getId() + ".";
            game.skipNextPlayer();
        }
        else if (discardedCard instanceof ReverseCard) {
            game.reverseDirection();
            effectMessage = "Reverse direction.";
        }

        if (discardedCard instanceof DrawTwoCard) {
            game.drawCardsForNextPlayer(2);
            effectMessage = "The next player draws two cards.";
        }

        if (discardedCard instanceof WildDrawFourCard) {
            game.changeColor(chosenColor);
            game.stackDrawFour();
            effectMessage = "Chose " + chosenColor
                    + ". Pending draw penalty: "
                    + game.getPendingDrawFourCount() + " cards.";
        }
        else if (discardedCard instanceof WildCard) {
            game.changeColor(chosenColor);
            effectMessage = "Chose " + chosenColor + ".";
        }

        game.checkForWinner();

        if (!game.isFinished()) {
            game.advanceTurn();
        }

        return effectMessage;
    }
}
