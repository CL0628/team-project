package entity;

import entity.card.Card;
import entity.card.CardColor;
import entity.card.CardType;
import entity.card.ColoredCard;
import entity.card.NumberCard;
import org.junit.jupiter.api.Test;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the composition and independence of standard UNO desks.
 */
public class DeckFactoryTest {
    private final DeckFactory factory = new DeckFactory();

    @Test
    void standardDeckContains108DistinctCardObjects() {
        final Deck deck = factory.createStandardDeck();

        assertEquals(108, deck.size());
        final Set<Card> identities = Collections.newSetFromMap(new IdentityHashMap<>());
        identities.addAll(deck.drawCards(108));
        assertEquals(108, identities.size());
    }

    @Test
    void eachColourHasOneZeroAndTwoOfEveryOtherNumber() {
        final Deck deck = factory.createStandardDeck();
        final List<Card> cards = deck.drawCards(deck.size());

        for (CardColor colour : CardColor.values()) {
            for (int number = 0; number <= 9; number++) {
                int count = 0;
                for (Card card : cards) {
                    if (card instanceof NumberCard) {
                        final NumberCard numberCard = (NumberCard) card;
                        if (numberCard.getColor() == colour && numberCard.getNumber() == number) {
                            count++;
                        }
                    }
                }
                assertEquals(number == 0 ? 1 : 2, count,
                        "Incorrect number card count: " + colour + " " + number);
            }
        }
    }

    @Test
    void eachColourHasTwoSkipsTwoReversesAndTwoDrawTwos() {
        final Deck deck = factory.createStandardDeck();
        final List<Card> cards = deck.drawCards(deck.size());

        for (CardColor colour : CardColor.values()) {
            for (CardType type : List.of(CardType.SKIP, CardType.REVERSE, CardType.DRAW_TWO)) {
                final long count = cards.stream()
                        .filter(card -> card instanceof ColoredCard)
                        .filter(card -> ((ColoredCard) card).getColor() == colour)
                        .filter(card -> card.getCardType() == type)
                        .count();
                assertEquals(2L, count, "Incorrect action card count: " + colour + " " + type);
            }
        }
    }

    @Test
    void standardDeckHasFourWildsAndFourWildDrawFours() {
        final Deck deck = factory.createStandardDeck();
        final List<Card> cards = deck.drawCards(deck.size());

        assertEquals(4L, cards.stream()
                .filter(card -> card.getCardType() == CardType.WILD).count());
        assertEquals(4L, cards.stream()
                .filter(card -> card.getCardType() == CardType.WILD_DRAW_FOUR).count());
    }

    @Test
    void separateDecksShareNeitherTheirPileNorTheirCardObjects() {
        final Deck first = factory.createStandardDeck();
        final Deck second = factory.createStandardDeck();
        assertNotSame(first, second);
        final List<Card> firstCards = first.drawCards(first.size());

        assertEquals(0, first.size());
        assertEquals(108, second.size());
        final Set<Card> identities = Collections.newSetFromMap(new IdentityHashMap<>());
        identities.addAll(firstCards);
        for (Card card : second.drawCards(second.size())) {
            assertTrue(identities.add(card), "Separate decks must not share card objects.");
        }
    }
}
