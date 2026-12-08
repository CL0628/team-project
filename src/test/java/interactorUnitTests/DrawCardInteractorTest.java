package interactorUnitTests;

import entity.Deck;
import entity.Game;
import entity.GameSetting;
import entity.Player;
import entity.card.Card;
import entity.card.CardColor;
import entity.card.NumberCard;
import java.util.List;
import org.junit.jupiter.api.Test;
import usecase.drawcard.DrawCardInputData;
import usecase.drawcard.DrawCardInteractor;
import usecase.drawcard.DrawCardDataAccessInterface;
import usecase.drawcard.DrawCardOutputBoundary;
import usecase.drawcard.DrawCardOutputData;
import usecase.ingame.InGameSnapshot;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the Draw Card use case using a fake data access object
 * and a recording presenter.
 */
public class DrawCardInteractorTest {

    private final FakeGameDataAccess dao = new FakeGameDataAccess();
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final DrawCardInteractor interactor = new DrawCardInteractor(dao, presenter);

    private Game createGame(int deckSize) {
        final Deck deck = new Deck();
        for (int index = 0; index < deckSize; index++) {
            deck.addCard(new NumberCard(CardColor.BLUE, index % 10));
        }
        final Game game = new Game(new GameSetting(1, 1),
                List.of(new Player("alice", List.of(new NumberCard(CardColor.RED, 1))),
                        new Player("bob", List.of(new NumberCard(CardColor.GREEN, 2)))),
                deck, new NumberCard(CardColor.RED, 5), CardColor.RED);
        dao.currentGame = game;
        return game;
    }

    @Test
    void drawsOneCardEvenWithPlayableCardAndEndsTurn() {
        final Game game = createGame(3);
        final Player alice = game.getCurrentPlayer();
        final Card topDiscard = game.getTopDiscard();
        alice.declareUno();

        interactor.execute(new DrawCardInputData("alice"));

        assertNull(presenter.error);
        assertNotNull(presenter.output);
        assertEquals(2, alice.getHand().size());
        assertSame(alice.getHand().get(1), presenter.output.getDrawnCard());
        assertEquals(2, game.getDrawPile().size());
        assertFalse(alice.hasDeclaredUno());
        assertEquals("bob", game.getCurrentPlayer().getId());
        assertSame(topDiscard, game.getTopDiscard());
        assertEquals(CardColor.RED, game.getCurrentColor());
        assertEquals(1, dao.saveCalls);
        assertSame(game, dao.savedGame);
        assertEquals("bob", dao.activePlayerWhenSaved);
    }

    @Test
    void publishesUpdatedHandOpponentsColourAndGameId() {
        final Game game = createGame(3);
        game.getPlayers().get(1).declareUno();
        game.changeColor(CardColor.YELLOW);

        interactor.execute(new DrawCardInputData("alice"));

        final InGameSnapshot snapshot = presenter.output.getInGameSnapshot();
        assertEquals("alice", snapshot.getLocalPlayerId());
        assertEquals("bob", snapshot.getActivePlayerId());
        assertEquals(game.getPlayers().get(0).getHand(), snapshot.getLocalPlayerHand());
        assertEquals(1, snapshot.getOpponents().size());
        assertEquals("bob", snapshot.getOpponents().get(0).getPlayerId());
        assertEquals(1, snapshot.getOpponents().get(0).getHandSize());
        assertTrue(snapshot.getOpponents().get(0).isUnoDeclared());
        assertEquals(2, snapshot.getDrawPileCount());
        assertEquals(CardColor.YELLOW, snapshot.getCurrentColor());
        assertEquals(game.getGameId(), snapshot.getGameId());
        assertFalse(snapshot.isGameFinished());
        assertFalse(snapshot.isDeclareUnoVisible());
        assertNull(snapshot.getWinnerId());
        assertNull(snapshot.getUnoWindowId());
    }

    @Test
    void rejectsMissingGame() {
        interactor.execute(new DrawCardInputData("alice"));

        assertFailure("No active game.");
    }

    @Test
    void rejectsFinishedGameWithoutDrawing() {
        final Game game = createGame(3);
        game.getCurrentPlayer().playCard(0);
        game.checkForWinner();

        interactor.execute(new DrawCardInputData("alice"));

        assertFailure("The game has already finished.");
        assertEquals(3, game.getDrawPile().size());
        assertEquals("alice", game.getCurrentPlayer().getId());
    }

    @Test
    void rejectsDrawWhileUnoWindowIsOpen() {
        final Game game = createGame(3);
        final Player alice = game.getCurrentPlayer();
        game.openUnoWindow(alice);
        final String windowId = game.getUnoWindowId();

        interactor.execute(new DrawCardInputData("alice"));

        assertFailure("Please declare UNO or wait for the five-second window to end.");
        assertEquals(1, alice.getHand().size());
        assertEquals(3, game.getDrawPile().size());
        assertSame(alice, game.getPendingUnoPlayer());
        assertEquals(windowId, game.getUnoWindowId());
        assertEquals("alice", game.getCurrentPlayer().getId());
    }

    @Test
    void rejectsWrongPlayerWithoutChangingGame() {
        final Game game = createGame(3);

        interactor.execute(new DrawCardInputData("bob"));

        assertFailure("It is not this player's turn.");
        assertEquals(3, game.getDrawPile().size());
        assertEquals(1, game.getCurrentPlayer().getHand().size());
        assertEquals("alice", game.getCurrentPlayer().getId());
    }

    @Test
    void drawsTwoForPendingDrawTwoAndClearsPenalty() {
        final Game game = createGame(8);
        game.stackDrawTwo();

        assertPenaltyDraw(game, 2);
    }

    @Test
    void drawsFourForPendingDrawFourAndClearsPenalty() {
        final Game game = createGame(8);
        game.stackDrawFour();

        assertPenaltyDraw(game, 4);
    }

    @Test
    void drawsEntireStackedPenaltyRatherThanOneCard() {
        final Game game = createGame(8);
        game.stackDrawTwo();
        game.stackDrawFour();

        assertPenaltyDraw(game, 6);
    }

    @Test
    void insufficientCardsPreservePenaltyHandTurnAndUno() {
        final Game game = createGame(1);
        final Player alice = game.getCurrentPlayer();
        alice.declareUno();
        game.stackDrawFour();

        interactor.execute(new DrawCardInputData("alice"));

        assertFailure("There are not enough cards to draw.");
        assertEquals(4, game.getPendingDrawCount());
        assertEquals(1, game.getDrawPile().size());
        assertEquals(1, alice.getHand().size());
        assertTrue(alice.hasDeclaredUno());
        assertEquals("alice", game.getCurrentPlayer().getId());
    }

    @Test
    void rejectsEmptyDeckWithoutAdvancingTurn() {
        final Game game = createGame(0);

        interactor.execute(new DrawCardInputData("alice"));

        assertFailure("There are not enough cards to draw.");
        assertEquals("alice", game.getCurrentPlayer().getId());
        assertEquals(1, game.getCurrentPlayer().getHand().size());
    }

    @Test
    void samePlayerCannotDrawAgainAfterTurnHasAdvanced() {
        final Game game = createGame(3);
        interactor.execute(new DrawCardInputData("alice"));
        presenter.output = null;
        dao.saveCalls = 0;

        interactor.execute(new DrawCardInputData("alice"));

        assertFailure("It is not this player's turn.");
        assertEquals(2, game.getPlayers().get(0).getHand().size());
        assertEquals(2, game.getDrawPile().size());
    }

    private void assertPenaltyDraw(Game game, int count) {
        final Player alice = game.getCurrentPlayer();
        interactor.execute(new DrawCardInputData("alice"));

        assertNull(presenter.error);
        assertNotNull(presenter.output);
        assertEquals(1 + count, alice.getHand().size());
        assertEquals(8 - count, game.getDrawPile().size());
        assertEquals(0, game.getPendingDrawCount());
        assertEquals("bob", game.getCurrentPlayer().getId());
        assertSame(alice.getHand().get(count), presenter.output.getDrawnCard());
        assertEquals(1, dao.saveCalls);
        assertSame(game, dao.savedGame);
    }

    private void assertFailure(String message) {
        assertEquals(message, presenter.error);
        assertNull(presenter.output);
        assertEquals(0, dao.saveCalls);
    }

    private static class FakeGameDataAccess implements DrawCardDataAccessInterface {
        private Game currentGame;
        private Game savedGame;
        private int saveCalls;
        private String activePlayerWhenSaved;

        @Override
        public Game getCurrentGame() {
            return currentGame;
        }

        @Override
        public void saveGame(Game game) {
            currentGame = game;
            savedGame = game;
            activePlayerWhenSaved = game.getCurrentPlayer().getId();
            saveCalls++;
        }
    }

    private static class RecordingPresenter implements DrawCardOutputBoundary {
        private DrawCardOutputData output;
        private String error;

        @Override
        public void prepareSuccessView(DrawCardOutputData outputData) {
            output = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

}
