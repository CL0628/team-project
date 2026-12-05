package use_case.ingame;

import entity.Game;
import entity.card.CardColor;
import entity.Player;
import entity.card.Card;
import entity.card.CardColor;
import entity.card.CardEffect;
import entity.card.ColorSelectable;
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

        if (discardedCard instanceof ColorSelectable) {
            ((ColorSelectable) discardedCard).getChosenColor(chosenColor);
        }
        if (discardedCard instanceof CardEffect) {
            effectMessage = ((CardEffect) discardedCard).applyEffect(game);
        }

        game.checkForWinner();

        if (!game.isFinished()) {
            game.advanceTurn();
        }

        return effectMessage;
    }
}
