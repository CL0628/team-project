package entity;

import entity.card.Card;
import entity.card.CardColor;
import entity.card.NumberCard;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the player's hand and UNO declaration state.
 */
public class PlayerTest {

    @Test
    void constructorStoresIdAndHandWithoutDeclaringUno() {
        final Card card = new NumberCard(CardColor.RED, 3);
        final Player player = new Player("alice", List.of(card));

        assertEquals("alice", player.getId());
        assertEquals(List.of(card), player.getHand());
        assertFalse(player.hasDeclaredUno());
    }

    @Test
    void constructorCopiesTheSuppliedHand() {
        final Card card = new NumberCard(CardColor.RED, 3);
        final List<Card> originalHand = new ArrayList<>(List.of(card));
        final Player player = new Player("alice", originalHand);

        originalHand.clear();

        assertEquals(List.of(card), player.getHand());
    }

    @Test
    void changingReturnedHandDoesNotChangePlayersHand() {
        final Card card = new NumberCard(CardColor.RED, 3);
        final Player player = new Player("alice", List.of(card));

        player.getHand().clear();

        assertEquals(List.of(card), player.getHand());
    }

    @Test
    void takeCardsAppendsCardsAndClearsUnoDeclaration() {
        final Card original = new NumberCard(CardColor.RED, 3);
        final Card firstDrawn = new NumberCard(CardColor.BLUE, 5);
        final Card secondDrawn = new NumberCard(CardColor.GREEN, 7);
        final Player player = new Player("alice", List.of(original));
        player.declareUno();

        player.takeCards(List.of(firstDrawn, secondDrawn));

        assertEquals(List.of(original, firstDrawn, secondDrawn), player.getHand());
        assertFalse(player.hasDeclaredUno());
    }

    @Test
    void takeCardsDoesNotRetainTheSuppliedList() {
        final Card card = new NumberCard(CardColor.BLUE, 5);
        final List<Card> drawnCards = new ArrayList<>(List.of(card));
        final Player player = new Player("alice", List.of());

        player.takeCards(drawnCards);
        drawnCards.clear();

        assertEquals(List.of(card), player.getHand());
    }

    @Test
    void playCardRemovesAndReturnsTheSelectedCardAndClearsUno() {
        final Card first = new NumberCard(CardColor.RED, 3);
        final Card selected = new NumberCard(CardColor.BLUE, 5);
        final Card last = new NumberCard(CardColor.GREEN, 7);
        final Player player = new Player("alice", List.of(first, selected, last));
        player.declareUno();

        final Card played = player.playCard(1);

        assertSame(selected, played);
        assertEquals(List.of(first, last), player.getHand());
        assertFalse(player.hasDeclaredUno());
    }

    @Test
    void playLastCardLeavesAnEmptyHand() {
        final Card card = new NumberCard(CardColor.RED, 3);
        final Player player = new Player("alice", List.of(card));

        assertSame(card, player.playCard(0));
        assertTrue(player.getHand().isEmpty());
    }

    @Test
    void invalidCardIndexDoesNotChangeHandOrUnoDeclaration() {
        final Card card = new NumberCard(CardColor.RED, 3);
        final Player player = new Player("alice", List.of(card));
        player.declareUno();

        assertThrows(IndexOutOfBoundsException.class, () -> player.playCard(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> player.playCard(1));

        assertEquals(List.of(card), player.getHand());
        assertTrue(player.hasDeclaredUno());
    }

    @Test
    void declareUnoRecordsTheDeclaration() {
        final Player player = new Player("alice",
                List.of(new NumberCard(CardColor.RED, 3)));

        player.declareUno();

        assertTrue(player.hasDeclaredUno());
    }

}
