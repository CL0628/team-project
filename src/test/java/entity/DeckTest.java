package entity;

import entity.card.Card;
import entity.card.CardColor;
import entity.card.NumberCard;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests drawing, shuffling, and dealing cards from a deck.
 */
public class DeckTest {

    @Test
    void newDeckIsEmpty() {
        assertEquals(0, new Deck().size());
    }

    @Test
    void addCardPlacesCardOnTop() {
        final Deck deck = new Deck();
        final Card first = new NumberCard(CardColor.RED, 1);
        final Card second = new NumberCard(CardColor.BLUE, 2);
        deck.addCard(first);
        deck.addCard(second);

    assertEquals(2, deck.size());
    assertSame(second, deck.drawCard());
    assertEquals(1, deck.size());
    assertSame(first, deck.drawCard());
    assertEquals(0, deck.size());
}

@Test
void drawCardFromEmptyDeckThrows() {
    final Deck deck = new Deck();

    assertThrows(IndexOutOfBoundsException.class, deck::drawCard);
    assertEquals(0, deck.size());
}

@Test
void drawCardsReturnsRequestedCardsInTopFirstOrder() {
    final Deck deck = new Deck();
    final Card bottom = new NumberCard(CardColor.RED, 1);
    final Card middle = new NumberCard(CardColor.BLUE, 2);
    final Card top = new NumberCard(CardColor.GREEN, 3);
    deck.addCard(bottom);
    deck.addCard(middle);
    deck.addCard(top);

    assertEquals(List.of(top, middle), deck.drawCards(2));
    assertEquals(1, deck.size());
    assertSame(bottom, deck.drawCard());
}

@Test
void drawZeroCardsLeavesDeckUnchanged() {
    final Deck deck = new Deck();
    final Card card = new NumberCard(CardColor.RED, 1);
    deck.addCard(card);

    assertTrue(deck.drawCards(0).isEmpty());
    assertEquals(1, deck.size());
    assertSame(card, deck.drawCard());
}

@Test
void drawAllCardsEmptiesDeck() {
    final Deck deck = new Deck();
    final Card first = new NumberCard(CardColor.RED, 1);
    final Card second = new NumberCard(CardColor.BLUE, 2);
    deck.addCard(first);
    deck.addCard(second);

    assertEquals(List.of(second, first), deck.drawCards(2));
    assertEquals(0, deck.size());
}

@Test
void shufflePreservesEveryCardIncludingDuplicateReferences() {
    final Deck deck = new Deck();
    final Card repeated = new NumberCard(CardColor.RED, 1);
    final Card other = new NumberCard(CardColor.BLUE, 2);
    final List<Card> original = List.of(repeated, repeated, other);
    for (Card card : original) {
        deck.addCard(card);
    }

    deck.shuffle();

    assertEquals(original.size(), deck.size());
    final List<Card> shuffled = deck.drawCards(deck.size());
    assertEquals(2, Collections.frequency(shuffled, repeated));
    assertEquals(1, Collections.frequency(shuffled, other));
}

@Test
void shuffleHandlesEmptyAndSingleCardDecks() {
    final Deck deck = new Deck();
    deck.shuffle();
    assertEquals(0, deck.size());

    final Card card = new NumberCard(CardColor.RED, 1);
    deck.addCard(card);
    deck.shuffle();

    assertEquals(1, deck.size());
    assertSame(card, deck.drawCard());
}

@Test
void dealCardsAddsRequestedCountToEachPlayerWithoutLosingCards() {
    final Deck deck = new Deck();
    final List<Card> cards = new ArrayList<>();
    for (int number = 0; number < 5; number++) {
        final Card card = new NumberCard(CardColor.RED, number);
        cards.add(card);
        deck.addCard(card);
    }
    final Card existing = new NumberCard(CardColor.BLUE, 9);
    final Player alice = new Player("alice", List.of(existing));
    final Player bob = new Player("bob", List.of());

    deck.dealCards(2, List.of(alice, bob));

    assertEquals(3, alice.getHand().size());
    assertEquals(2, bob.getHand().size());
    assertSame(existing, alice.getHand().get(0));
    assertEquals(1, deck.size());
    final List<Card> distributed = new ArrayList<>(alice.getHand());
    distributed.remove(existing);
    distributed.addAll(bob.getHand());
    distributed.add(deck.drawCard());
    for (Card card : cards) {
        assertEquals(1, Collections.frequency(distributed, card));
    }
}

@Test
void dealZeroCardsOrDealToNoPlayersLeavesCardsUnchanged() {
    final Deck deck = new Deck();
    final Card card = new NumberCard(CardColor.RED, 1);
    deck.addCard(card);
    final Player player = new Player("alice", List.of());

    deck.dealCards(0, List.of(player));
    deck.dealCards(2, List.of());

    assertTrue(player.getHand().isEmpty());
    assertEquals(1, deck.size());
    assertSame(card, deck.drawCard());
}


}
