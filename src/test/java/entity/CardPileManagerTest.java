package entity;

import entity.card.Card;
import entity.card.CardColor;
import entity.card.NumberCard;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CardPileManagerTest {
    @Test
    void eachDiscardBecomesTheTopCard() {
        final Card first = new NumberCard(CardColor.RED, 1);
        final Card second = new NumberCard(CardColor.RED, 2);
        final Card third = new NumberCard(CardColor.RED, 3);
        final CardPileManager piles = new CardPileManager(new Deck(), first);

        assertSame(first, piles.getTopDiscard());
        piles.addToDiscardPile(second);
        assertSame(second, piles.getTopDiscard());
        piles.addToDiscardPile(third);
        assertSame(third, piles.getTopDiscard());
        assertEquals(List.of(first, second, third), piles.getDiscardPile());
    }

    @Test
    void previousDiscardSnapshotStaysUnchangedAndCannotBeModified() {
        final Card first = new NumberCard(CardColor.RED, 1);
        final Card second = new NumberCard(CardColor.RED, 2);
        final CardPileManager piles = new CardPileManager(new Deck(), first);
        final List<Card> snapshot = piles.getDiscardPile();

        piles.addToDiscardPile(second);

        assertEquals(List.of(first), snapshot);
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(second));
        assertEquals(List.of(first, second), piles.getDiscardPile());
    }
}
