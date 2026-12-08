package entity;

import entity.card.Card;
import entity.card.CardColor;
import entity.card.DrawTwoCard;
import entity.card.NumberCard;
import entity.card.WildCard;
import entity.card.WildDrawFourCard;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {
    @Test
    void allowsDrawTwoOrWildDrawFourOnPendingDrawTwo() {
        final Game game = gameWith(new DrawTwoCard(CardColor.RED), new Deck(), List.of(red(7)));
        game.stackDrawTwo();

        assertTrue(game.canPlayCard(new DrawTwoCard(CardColor.BLUE)));
        assertTrue(game.canPlayCard(new WildDrawFourCard()));
        assertFalse(game.canPlayCard(red(5)));
        assertFalse(game.canPlayCard(new WildCard()));
    }

    @Test
    void allowsOnlyWildDrawFourOnPendingDrawFour() {
        final Game game = gameWith(new WildDrawFourCard(), new Deck(), List.of(red(7)));
        game.stackDrawFour();

        assertTrue(game.canPlayCard(new WildDrawFourCard()));
        assertFalse(game.canPlayCard(new DrawTwoCard(CardColor.RED)));
        assertFalse(game.canPlayCard(red(5)));
        assertFalse(game.canPlayCard(new WildCard()));
    }

    @Test
    void insufficientDrawDoesNotChangeTheCurrentPlayersHandOrDeck() {
        final Card inHand = red(7);
        final Card inDeck = red(8);
        final Deck deck = new Deck();
        deck.addCard(inDeck);
        final Game game = gameWith(red(1), deck, List.of(inHand));
        final Player current = game.getCurrentPlayer();

        assertThrows(IllegalStateException.class, () -> game.drawCardsForCurrentPlayer(2));

        assertEquals(List.of(inHand), current.getHand());
        assertEquals(1, deck.size());
        assertSame(inDeck, deck.drawCard());
    }

    @Test
    void insufficientDrawDoesNotChangeTheNextPlayersHandOrDeck() {
        final Card inDeck = red(8);
        final Deck deck = new Deck();
        deck.addCard(inDeck);
        final Game game = gameWith(red(1), deck, List.of(red(7)));
        final Player next = game.getNextPlayer();
        final List<Card> originalHand = next.getHand();

        assertThrows(IllegalStateException.class, () -> game.drawCardsForNextPlayer(2));

        assertEquals(originalHand, next.getHand());
        assertEquals(1, deck.size());
        assertSame(inDeck, deck.drawCard());
    }

    @Test
    void unoPenaltyDrawsTwoForThePendingPlayerAndClosesTheWindow() {
        final Card lastCard = red(7);
        final Card bottom = red(8);
        final Card top = red(9);
        final Deck deck = new Deck();
        deck.addCard(bottom);
        deck.addCard(top);
        final Game game = gameWith(red(1), deck, List.of(lastCard));
        final Player pending = game.getCurrentPlayer();
        game.openUnoWindow(pending);
        assertNotNull(game.getUnoWindowId());
        game.advanceTurn();
        final List<Card> otherHand = game.getCurrentPlayer().getHand();

        assertTrue(game.applyPendingUnoPenalty());

        assertEquals(List.of(lastCard, top, bottom), pending.getHand());
        assertEquals(otherHand, game.getCurrentPlayer().getHand());
        assertEquals(0, deck.size());
        assertNull(game.getPendingUnoPlayer());
        assertNull(game.getUnoWindowId());
        assertFalse(game.applyPendingUnoPenalty());
    }

    @Test
    void unoDeclarationPreventsPenaltyAndClearsTheWindow() {
        final Card lastCard = red(7);
        final Deck deck = new Deck();
        deck.addCard(red(8));
        deck.addCard(red(9));
        final Game game = gameWith(red(1), deck, List.of(lastCard));
        final Player pending = game.getCurrentPlayer();
        game.openUnoWindow(pending);
        pending.declareUno();

        assertFalse(game.applyPendingUnoPenalty());

        assertEquals(List.of(lastCard), pending.getHand());
        assertEquals(2, deck.size());
        assertNull(game.getPendingUnoPlayer());
        assertNull(game.getUnoWindowId());
    }

    @Test
    void insufficientUnoPenaltyLeavesHandDeckAndWindowIntact() {
        final Card lastCard = red(7);
        final Deck deck = new Deck();
        deck.addCard(red(8));
        final Game game = gameWith(red(1), deck, List.of(lastCard));
        final Player pending = game.getCurrentPlayer();
        game.openUnoWindow(pending);
        final String windowId = game.getUnoWindowId();

        assertThrows(IllegalStateException.class, game::applyPendingUnoPenalty);

        assertEquals(List.of(lastCard), pending.getHand());
        assertEquals(1, deck.size());
        assertSame(pending, game.getPendingUnoPlayer());
        assertEquals(windowId, game.getUnoWindowId());
    }

    @Test
    void recordedWinnerPreventsFurtherTurns() {
        final Game game = gameWith(red(1), new Deck(), List.of());
        game.checkForWinner();

        assertTrue(game.isFinished());
        assertEquals("alice", game.getWinnerId());
        assertThrows(IllegalStateException.class, game::advanceTurn);
        assertEquals("alice", game.getCurrentPlayer().getId());
        assertEquals("alice", game.getWinnerId());
    }

    private static Game gameWith(Card discard, Deck deck, List<Card> hand) {
        return new Game(new GameSetting(1, 4),
                List.of(new Player("alice", hand), new Player("bob", List.of(red(6)))),
                deck, discard, CardColor.RED);
    }

    private static NumberCard red(int number) {
        return new NumberCard(CardColor.RED, number);
    }
}
