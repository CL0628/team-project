package entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TurnManagerTest {
    @Test
    void wrapsAroundInBothDirections() {
        final TurnManager turns = new TurnManager(3);
        turns.advanceTurn();
        turns.advanceTurn();
        assertEquals(2, turns.getCurrentPlayerIndex());
        assertEquals(0, turns.getNextPlayerIndex());

        turns.advanceTurn();
        assertEquals(0, turns.getCurrentPlayerIndex());

        turns.reverseDirection();
        assertEquals(Direction.ANTICLOCKWISE, turns.getDirection());
        assertEquals(2, turns.getNextPlayerIndex());
        turns.advanceTurn();
        assertEquals(2, turns.getCurrentPlayerIndex());
    }

    @Test
    void skipIsConsumedByOneAdvance() {
        final TurnManager turns = new TurnManager(4);
        turns.skipNextPlayer();

        turns.advanceTurn();
        assertEquals(2, turns.getCurrentPlayerIndex());

        turns.advanceTurn();
        assertEquals(3, turns.getCurrentPlayerIndex());
    }

    @Test
    void reverseInTwoPlayerGameGivesSamePlayerOneExtraTurn() {
        final TurnManager turns = new TurnManager(2);
        turns.advanceTurn();
        assertEquals(1, turns.getCurrentPlayerIndex());

        turns.reverseDirection();
        turns.advanceTurn();
        assertEquals(1, turns.getCurrentPlayerIndex());

        turns.advanceTurn();
        assertEquals(0, turns.getCurrentPlayerIndex());
    }
}
