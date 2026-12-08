package interactorUnitTests;

import entity.Deck;
import entity.Game;
import entity.GameSetting;
import entity.Player;
import entity.card.CardColor;
import entity.card.NumberCard;
import java.util.List;
import org.junit.jupiter.api.Test;
import usecase.declareUno.DeclareUnoDataAccessInterface;
import usecase.declareUno.DeclareUnoInputData;
import usecase.declareUno.DeclareUnoInteractor;
import usecase.declareUno.DeclareUnoOutputBoundary;
import usecase.declareUno.DeclareUnoOutputData;
import usecase.declareUno.UnoTimeoutInputData;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests UNO declarations and timeouts using a fake DAO and recording presenter.
 */
public class DeclareUNOInteractorTest {

    private final FakeDataAccess dao = new FakeDataAccess();
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final DeclareUnoInteractor interactor = new DeclareUnoInteractor(dao, presenter);

    private Game createGame(int cardsInDeck) {
        final Deck deck = new Deck();
        for (int index = 0; index < cardsInDeck; index++) {
            deck.addCard(new NumberCard(CardColor.BLUE, index % 10));
        }
        final Game game = new Game(new GameSetting(1, 1),
                List.of(new Player("alice", List.of(new NumberCard(CardColor.RED, 1))),
                        new Player("bob", List.of(new NumberCard(CardColor.GREEN, 2)))),
                deck, new NumberCard(CardColor.RED, 5), CardColor.RED);
        dao.game = game;
        return game;
    }

    private UnoTimeoutInputData openWindow(Game game) {
        game.openUnoWindow(game.getCurrentPlayer());
        return new UnoTimeoutInputData(game.getGameId(), game.getUnoWindowId(), "alice");
    }

    @Test
    void declaresUnoForCurrentPlayerWithOneCard() {
        final Game game = createGame(3);

        interactor.execute(new DeclareUnoInputData("alice"));

        assertTrue(game.getCurrentPlayer().hasDeclaredUno());
        assertEquals(1, dao.saves);
        assertSame(game, dao.savedGame);
        assertNotNull(presenter.success);
        assertNull(presenter.error);
        assertNull(presenter.timeout);
        assertEquals("alice", presenter.success.getInGameSnapshot().getLocalPlayerId());
        assertEquals("alice", presenter.success.getInGameSnapshot().getActivePlayerId());
        assertEquals(game.getGameId(), presenter.success.getInGameSnapshot().getGameId());
        assertEquals(1, presenter.success.getInGameSnapshot().getLocalPlayerHand().size());
        assertEquals("bob", presenter.success.getInGameSnapshot().getOpponents().get(0).getPlayerId());
        assertEquals(3, game.getDrawPile().size());
    }

    @Test
    void pendingPlayerCanDeclareAfterTurnAdvancesAndClosesWindow() {
        final Game game = createGame(3);
        final Player alice = game.getCurrentPlayer();
        openWindow(game);
        game.advanceTurn();

        interactor.execute(new DeclareUnoInputData("alice"));

        assertTrue(alice.hasDeclaredUno());
        assertNull(game.getPendingUnoPlayer());
        assertNull(game.getUnoWindowId());
        assertEquals("bob", game.getCurrentPlayer().getId());
        assertEquals("bob", presenter.success.getInGameSnapshot().getActivePlayerId());
        assertNull(presenter.success.getInGameSnapshot().getUnoWindowId());
        assertEquals(1, dao.saves);
    }

    @Test
    void rejectsMissingGame() {
        interactor.execute(new DeclareUnoInputData("alice"));
        assertFailure("No active game.");
    }

    @Test
    void rejectsFinishedGame() {
        final Game game = createGame(3);
        game.getCurrentPlayer().playCard(0);
        game.checkForWinner();

        interactor.execute(new DeclareUnoInputData("alice"));

        assertFailure("The game has already finished.");
    }

    @Test
    void rejectsNullInput() {
        final Game game = createGame(3);
        interactor.execute(null);
        assertFailure("It is not this player's turn.");
        assertFalse(game.getCurrentPlayer().hasDeclaredUno());
    }

    @Test
    void rejectsWrongPlayer() {
        final Game game = createGame(3);
        interactor.execute(new DeclareUnoInputData("bob"));
        assertFailure("It is not this player's turn.");
        assertFalse(game.getCurrentPlayer().hasDeclaredUno());
    }

    @Test
    void currentPlayerCannotDeclareForAnotherPlayersPendingWindow() {
        final Game game = createGame(3);
        final UnoTimeoutInputData timeout = openWindow(game);
        game.advanceTurn();

        interactor.execute(new DeclareUnoInputData("bob"));

        assertFailure("It is not this player's turn.");
        assertEquals(timeout.getWindowId(), game.getUnoWindowId());
        assertFalse(game.getCurrentPlayer().hasDeclaredUno());
    }

    @Test
    void rejectsMoreThanOneCard() {
        final Game game = createGame(3);
        game.getCurrentPlayer().takeCards(List.of(new NumberCard(CardColor.BLUE, 4)));

        interactor.execute(new DeclareUnoInputData("alice"));

        assertFailure("You can only declare UNO with exactly one card.");
        assertFalse(game.getCurrentPlayer().hasDeclaredUno());
    }

    @Test
    void rejectsEmptyHandWhenWinnerHasNotYetBeenRecorded() {
        final Game game = createGame(3);
        game.getCurrentPlayer().playCard(0);

        interactor.execute(new DeclareUnoInputData("alice"));

        assertFailure("You can only declare UNO with exactly one card.");
    }

    @Test
    void rejectsRepeatedDeclaration() {
        final Game game = createGame(3);
        game.getCurrentPlayer().declareUno();

        interactor.execute(new DeclareUnoInputData("alice"));

        assertFailure("You have already declared UNO.");
        assertTrue(game.getCurrentPlayer().hasDeclaredUno());
    }

    @Test
    void matchingTimeoutPenalizesPendingPlayerRatherThanCurrentPlayer() {
        final Game game = createGame(3);
        final Player alice = game.getCurrentPlayer();
        final UnoTimeoutInputData timeout = openWindow(game);
        game.advanceTurn();

        interactor.handleTimeout(timeout);

        assertEquals(3, alice.getHand().size());
        assertEquals(1, game.getCurrentPlayer().getHand().size());
        assertEquals("bob", game.getCurrentPlayer().getId());
        assertEquals(1, game.getDrawPile().size());
        assertNull(game.getPendingUnoPlayer());
        assertNull(game.getUnoWindowId());
        assertEquals(1, dao.saves);
        assertNotNull(presenter.timeout);
        assertNull(presenter.success);
        assertNull(presenter.error);
        assertEquals("alice", presenter.timeout.getInGameSnapshot().getLocalPlayerId());
        assertEquals(3, presenter.timeout.getInGameSnapshot().getLocalPlayerHand().size());
        assertNull(presenter.timeout.getInGameSnapshot().getUnoWindowId());
    }

    @Test
    void ignoresTimeoutWhenNoGameExists() {
        interactor.handleTimeout(new UnoTimeoutInputData("game", "window", "alice"));
        assertIgnoredTimeout();
    }

    @Test
    void ignoresNullTimeoutInput() {
        createGame(3);
        interactor.handleTimeout(null);
        assertIgnoredTimeout();
    }

    @Test
    void ignoresTimeoutForFinishedGame() {
        final Game game = createGame(3);
        final UnoTimeoutInputData timeout = openWindow(game);
        game.getCurrentPlayer().playCard(0);
        game.checkForWinner();

        interactor.handleTimeout(timeout);

        assertIgnoredTimeout();
        assertEquals(3, game.getDrawPile().size());
    }

    @Test
    void ignoresTimeoutFromAnotherGame() {
        final Game game = createGame(3);
        final UnoTimeoutInputData timeout = openWindow(game);

        interactor.handleTimeout(new UnoTimeoutInputData("other-game", timeout.getWindowId(), "alice"));

        assertIgnoredTimeout();
        assertEquals(timeout.getWindowId(), game.getUnoWindowId());
    }

    @Test
    void ignoresOldTimeoutAfterNewWindowOpens() {
        final Game game = createGame(3);
        final UnoTimeoutInputData oldTimeout = openWindow(game);
        game.closeUnoWindow();
        final UnoTimeoutInputData currentTimeout = openWindow(game);

        interactor.handleTimeout(oldTimeout);

        assertIgnoredTimeout();
        assertEquals(currentTimeout.getWindowId(), game.getUnoWindowId());
        assertEquals(1, game.getCurrentPlayer().getHand().size());
    }

    @Test
    void ignoresTimeoutForWrongPlayer() {
        final Game game = createGame(3);
        final UnoTimeoutInputData timeout = openWindow(game);

        interactor.handleTimeout(new UnoTimeoutInputData(game.getGameId(), timeout.getWindowId(), "bob"));

        assertIgnoredTimeout();
        assertEquals(timeout.getWindowId(), game.getUnoWindowId());
    }

    @Test
    void ignoresTimeoutAfterWindowWasClosed() {
        final Game game = createGame(3);
        final UnoTimeoutInputData timeout = openWindow(game);
        game.closeUnoWindow();

        interactor.handleTimeout(timeout);

        assertIgnoredTimeout();
        assertEquals(1, game.getCurrentPlayer().getHand().size());
    }

    @Test
    void timeoutDoesNotPenalizePlayerWhoAlreadyDeclared() {
        final Game game = createGame(3);
        final UnoTimeoutInputData timeout = openWindow(game);
        game.getCurrentPlayer().declareUno();

        interactor.handleTimeout(timeout);

        assertEquals(1, game.getCurrentPlayer().getHand().size());
        assertEquals(3, game.getDrawPile().size());
        assertNull(game.getUnoWindowId());
        assertEquals(1, dao.saves);
        assertNull(presenter.timeout);
        assertNull(presenter.success);
        assertNull(presenter.error);
    }

    @Test
    void timeoutDoesNotPenalizePlayerWhoseHandNoLongerHasOneCard() {
        final Game game = createGame(3);
        final UnoTimeoutInputData timeout = openWindow(game);
        game.getCurrentPlayer().takeCards(List.of(new NumberCard(CardColor.BLUE, 9)));

        interactor.handleTimeout(timeout);

        assertEquals(2, game.getCurrentPlayer().getHand().size());
        assertEquals(3, game.getDrawPile().size());
        assertNull(game.getUnoWindowId());
        assertEquals(1, dao.saves);
        assertNull(presenter.timeout);
        assertNull(presenter.error);
    }

    @Test
    void insufficientPenaltyCardsReportErrorWithoutClosingWindow() {
        final Game game = createGame(1);
        final UnoTimeoutInputData timeout = openWindow(game);

        interactor.handleTimeout(timeout);

        assertFailure("There are not enough cards to draw.");
        assertEquals(1, game.getCurrentPlayer().getHand().size());
        assertEquals(1, game.getDrawPile().size());
        assertEquals(timeout.getWindowId(), game.getUnoWindowId());
    }

    private void assertFailure(String message) {
        assertEquals(message, presenter.error);
        assertNull(presenter.success);
        assertNull(presenter.timeout);
        assertEquals(0, dao.saves);
    }

    private void assertIgnoredTimeout() {
        assertNull(presenter.error);
        assertNull(presenter.success);
        assertNull(presenter.timeout);
        assertEquals(0, dao.saves);
    }

    private static class FakeDataAccess implements DeclareUnoDataAccessInterface {
        private Game game;
        private Game savedGame;
        private int saves;

        @Override
        public Game getCurrentGame() {
            return game;
        }

        @Override
        public void saveGame(Game updatedGame) {
            game = updatedGame;
            savedGame = updatedGame;
            saves++;
        }
    }

    private static class RecordingPresenter implements DeclareUnoOutputBoundary {
        private DeclareUnoOutputData success;
        private DeclareUnoOutputData timeout;
        private String error;

        @Override
        public void prepareSuccessView(DeclareUnoOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareTimeoutView(DeclareUnoOutputData outputData) {
            timeout = outputData;
        }

        @Override
        public void prepareFailView(String message) {
            error = message;
        }
    }
}
