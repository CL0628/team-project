package interactorIntegrationTests;

import dataaccess.InMemoryGameDataAccessObject;
import entity.Deck;
import entity.Game;
import entity.GameSetting;
import entity.Player;
import entity.card.Card;
import entity.card.CardColor;
import entity.card.NumberCard;
import interfaceadapter.drawcard.DrawCardController;
import interfaceadapter.drawcard.DrawCardPresenter;
import interfaceadapter.ingame.InGameState;
import interfaceadapter.ingame.InGameViewModel;
import java.util.List;
import org.junit.jupiter.api.Test;
import usecase.drawcard.DrawCardInteractor;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Exercises the real draw-card controller, use case, DAO, presenter and view model together.
 */
public class DrawCardInteractorIntegrationTests {

    private final InMemoryGameDataAccessObject dao = new InMemoryGameDataAccessObject();
    private final InGameViewModel viewModel = new InGameViewModel();
    private final DrawCardController controller = new DrawCardController(
            new DrawCardInteractor(dao, new DrawCardPresenter(viewModel)));
    private int notifications;

    private Game createGame(int deckSize) {
        final Deck deck = new Deck();
        for (int index = 0; index < deckSize; index++) {
            deck.addCard(new NumberCard(CardColor.BLUE, index % 10));
        }
        final Game game = new Game(new GameSetting(1, 1),
                List.of(new Player("alice", List.of(new NumberCard(CardColor.RED, 1))),
                        new Player("bob", List.of(new NumberCard(CardColor.GREEN, 2)))),
                deck, new NumberCard(CardColor.RED, 5), CardColor.RED);
        dao.saveGame(game);
        return game;
    }

    private void observeChanges() {
        viewModel.addListener(() -> notifications++);
    }

    @Test
    void drawingUpdatesStoredGameAndPublishesHandTurnAndColour() {
        final Game game = createGame(3);
        game.changeColor(CardColor.YELLOW);
        observeChanges();

        controller.execute("alice");

        final InGameState state = viewModel.getState();
        assertSame(game, dao.getCurrentGame());
        assertEquals(2, game.getPlayers().get(0).getHand().size());
        assertEquals("bob", game.getCurrentPlayer().getId());
        assertEquals("alice", state.getLocalPlayerId());
        assertEquals("bob", state.getActivePlayerId());
        assertEquals(game.getPlayers().get(0).getHand(), state.getCurrentPlayerHand());
        assertEquals("bob", state.getOtherPlayers().get(0).getPlayerId());
        assertEquals(1, state.getOtherPlayers().get(0).getHandSize());
        assertEquals(2, state.getDrawPileCount());
        assertEquals(CardColor.YELLOW, state.getCurrentColor());
        assertSame(game.getTopDiscard(), state.getTopDiscardCard());
        assertEquals(game.getGameId(), state.getGameId());
        assertEquals("Card drawn.", state.getStatusMessage());
        assertFalse(state.isGameFinished());
        assertEquals(1, notifications);
    }

    @Test
    void stackedPenaltyUpdatesHandAndClearsPenaltyInStoredGame() {
        final Game game = createGame(8);
        game.stackDrawTwo();
        game.stackDrawFour();
        observeChanges();

        controller.execute("alice");

        assertEquals(7, dao.getCurrentGame().getPlayers().get(0).getHand().size());
        assertEquals(0, dao.getCurrentGame().getPendingDrawCount());
        assertEquals(7, viewModel.getState().getCurrentPlayerHand().size());
        assertEquals(2, viewModel.getState().getDrawPileCount());
        assertEquals("bob", viewModel.getState().getActivePlayerId());
        assertEquals("Card drawn.", viewModel.getState().getStatusMessage());
        assertEquals(1, notifications);
    }

    @Test
    void repeatedRequestShowsErrorWhilePreservingPreviouslyPublishedTable() {
        final Game game = createGame(3);
        observeChanges();
        controller.execute("alice");
        final InGameState state = viewModel.getState();
        final List<Card> hand = List.copyOf(state.getCurrentPlayerHand());

        controller.execute("alice");

        assertSame(state, viewModel.getState());
        assertEquals(hand, state.getCurrentPlayerHand());
        assertEquals("bob", state.getActivePlayerId());
        assertEquals(2, state.getDrawPileCount());
        assertEquals("It is not this player's turn.", state.getStatusMessage());
        assertEquals(2, game.getPlayers().get(0).getHand().size());
        assertEquals(2, game.getDrawPile().size());
        assertEquals(2, notifications);
    }

    @Test
    void missingGamePublishesErrorAndNotifiesView() {
        final InGameState originalState = viewModel.getState();
        observeChanges();

        controller.execute("alice");

        assertSame(originalState, viewModel.getState());
        assertEquals("No active game.", originalState.getStatusMessage());
        assertEquals(1, notifications);
    }

    @Test
    void openUnoWindowPublishesErrorWithoutDrawingOrClosingWindow() {
        final Game game = createGame(3);
        game.openUnoWindow(game.getCurrentPlayer());
        final String windowId = game.getUnoWindowId();
        observeChanges();

        controller.execute("alice");

        assertEquals("Please declare UNO or wait for the five-second window to end.",
                viewModel.getState().getStatusMessage());
        assertEquals(1, game.getCurrentPlayer().getHand().size());
        assertEquals(3, game.getDrawPile().size());
        assertEquals(windowId, game.getUnoWindowId());
        assertEquals("alice", game.getCurrentPlayer().getId());
        assertEquals(1, notifications);
    }

    @Test
    void insufficientCardsPublishErrorAndPreservePendingPenalty() {
        final Game game = createGame(1);
        game.stackDrawFour();
        observeChanges();

        controller.execute("alice");

        assertEquals("There are not enough cards to draw.",
                viewModel.getState().getStatusMessage());
        assertEquals(4, dao.getCurrentGame().getPendingDrawCount());
        assertEquals(1, game.getCurrentPlayer().getHand().size());
        assertEquals(1, game.getDrawPile().size());
        assertEquals("alice", game.getCurrentPlayer().getId());
        assertEquals(1, notifications);
    }
}
