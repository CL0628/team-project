package interactorIntegrationTests;

import dataaccess.InMemoryGameDataAccessObject;
import entity.Deck;
import entity.Game;
import entity.GameSetting;
import entity.Player;
import entity.card.CardColor;
import entity.card.NumberCard;
import interfaceadapter.declareuno.DeclareUnoController;
import interfaceadapter.declareuno.DeclareUnoPresenter;
import interfaceadapter.ingame.InGameState;
import interfaceadapter.ingame.InGameViewModel;
import java.util.List;
import org.junit.jupiter.api.Test;
import usecase.declareuno.DeclareUnoInteractor;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the real UNO controller, interactor, DAO, presenter and view model together.
 */
public class DeclareUNOInteractorIntegrationTests {

    private final InMemoryGameDataAccessObject dao = new InMemoryGameDataAccessObject();
    private final InGameViewModel viewModel = new InGameViewModel();
    private final DeclareUnoController controller = new DeclareUnoController(
            new DeclareUnoInteractor(dao, new DeclareUnoPresenter(viewModel)));
    private int notifications;

    private Game createGame() {
        final Deck deck = new Deck();
        for (int number = 0; number < 3; number++) {
            deck.addCard(new NumberCard(CardColor.BLUE, number));
        }
        final Game game = new Game(new GameSetting(1, 1),
                List.of(new Player("alice", List.of(new NumberCard(CardColor.RED, 1))),
                        new Player("bob", List.of(new NumberCard(CardColor.GREEN, 2)))),
                deck, new NumberCard(CardColor.RED, 5), CardColor.RED);
        dao.saveGame(game);
        viewModel.addListener(() -> notifications++);
        return game;
    }

    @Test
    void declarationClosesWindowAndPublishesSuccessAfterTurnAdvances() {
        final Game game = createGame();
        final Player alice = game.getCurrentPlayer();
        game.openUnoWindow(alice);
        game.advanceTurn();

        controller.execute("alice");

        assertTrue(dao.getCurrentGame().getPlayers().get(0).hasDeclaredUno());
        assertNull(game.getUnoWindowId());
        final InGameState state = viewModel.getState();
        assertEquals("UNO declared!", state.getStatusMessage());
        assertEquals("alice", state.getLocalPlayerId());
        assertEquals("bob", state.getActivePlayerId());
        assertEquals(1, state.getCurrentPlayerHand().size());
        assertEquals(game.getGameId(), state.getGameId());
        assertNull(state.getUnoWindowId());
        assertFalse(state.isDeclareUnoVisible());
        assertEquals(1, notifications);
    }

    @Test
    void timeoutDrawsPenaltyAndPublishesUpdatedHand() {
        final Game game = createGame();
        game.openUnoWindow(game.getCurrentPlayer());
        final String windowId = game.getUnoWindowId();
        game.advanceTurn();

        controller.handleTimeout(game.getGameId(), windowId, "alice");

        assertEquals(3, dao.getCurrentGame().getPlayers().get(0).getHand().size());
        assertNull(game.getPendingUnoPlayer());
        final InGameState state = viewModel.getState();
        assertEquals("UNO missed! You drew two penalty cards.", state.getStatusMessage());
        assertEquals(3, state.getCurrentPlayerHand().size());
        assertEquals(1, state.getDrawPileCount());
        assertEquals("bob", state.getActivePlayerId());
        assertNull(state.getUnoWindowId());
        assertEquals(1, notifications);
    }

    @Test
    void timeoutAfterSuccessfulDeclarationDoesNotChangePublishedState() {
        final Game game = createGame();
        game.openUnoWindow(game.getCurrentPlayer());
        final String windowId = game.getUnoWindowId();
        controller.execute("alice");
        final InGameState state = viewModel.getState();

        controller.handleTimeout(game.getGameId(), windowId, "alice");

        assertSame(state, viewModel.getState());
        assertEquals("UNO declared!", state.getStatusMessage());
        assertEquals(1, game.getPlayers().get(0).getHand().size());
        assertEquals(3, game.getDrawPile().size());
        assertEquals(1, notifications);
    }

    @Test
    void repeatedTimeoutAppliesOnlyOnePenaltyAndOneNotification() {
        final Game game = createGame();
        game.openUnoWindow(game.getCurrentPlayer());
        final String windowId = game.getUnoWindowId();

        controller.handleTimeout(game.getGameId(), windowId, "alice");
        controller.handleTimeout(game.getGameId(), windowId, "alice");

        assertEquals(3, game.getPlayers().get(0).getHand().size());
        assertEquals(1, game.getDrawPile().size());
        assertEquals(1, notifications);
    }

    @Test
    void repeatedDeclarationShowsErrorWithoutReplacingTable() {
        createGame();
        controller.execute("alice");
        final InGameState state = viewModel.getState();

        controller.execute("alice");

        assertSame(state, viewModel.getState());
        assertEquals("You have already declared UNO.", state.getStatusMessage());
        assertEquals(1, state.getCurrentPlayerHand().size());
        assertEquals(2, notifications);
    }

    @Test
    void missingGamePublishesError() {
        viewModel.addListener(() -> notifications++);

        controller.execute("alice");

        assertEquals("No active game.", viewModel.getState().getStatusMessage());
        assertEquals(1, notifications);
    }
}
