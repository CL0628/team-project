package interface_adapter.ingame;

import data_access.InMemoryGameDataAccessObject;
import entity.Deck;
import entity.Direction;
import entity.Game;
import entity.Player;
import entity.gameSetting;
import entity.card.CardColor;
import entity.card.NumberCard;
import interface_adapter.ViewManagerModel;
import interface_adapter.playcard.PlayCardPresenter;
import interface_adapter.ViewManagerModel;
import org.junit.jupiter.api.Test;
import use_case.botturns.BotTurnsInputBoundary;
import use_case.botturns.BotTurnsInteractor;
import use_case.ingame.CardPlayService;
import use_case.ingame.InGameSnapshot;
import use_case.ingame.PlayerSnapshot;
import use_case.playcard.PlayCardInputData;
import use_case.playcard.PlayCardInteractor;
import use_case.playcard.PlayCardOutputData;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InGamePresentationTest {

    @Test
    void presenterPublishesCompleteTableSnapshot() {
        final InGameViewModel viewModel = new InGameViewModel();
        final AtomicInteger notifications = new AtomicInteger();
        viewModel.addListener(notifications::incrementAndGet);
        final InGameSnapshot snapshot = new InGameSnapshot(
                "alice", "alice", List.of(new NumberCard(CardColor.RED, 4)),
                List.of(new PlayerSnapshot("bot", 3, true)),
                new NumberCard(CardColor.YELLOW, 1), 41, Direction.CLOCKWISE,
                true, false, null);
        final PlayCardOutputData output = new PlayCardOutputData(
                new NumberCard(CardColor.RED, 4), snapshot.getLocalPlayerHand(), "bot",
                CardColor.RED, "Card played.", false, null, snapshot);

        new PlayCardPresenter(new ViewManagerModel(), viewModel).prepareSuccessView(output);

        final InGameState state = viewModel.getState();
        assertEquals("alice", state.getLocalPlayerId());
        assertEquals("alice", state.getActivePlayerId());
        assertEquals(1, state.getCurrentPlayerHand().size());
        assertEquals(1, state.getOtherPlayers().size());
        assertEquals("bot", state.getOtherPlayers().get(0).getPlayerId());
        assertTrue(state.getOtherPlayers().get(0).isUnoDeclared());
        assertEquals(41, state.getDrawPileCount());
        assertEquals("Card played.", state.getStatusMessage());
        assertEquals(1, notifications.get());
    }

    @Test
    void presenterPreservesTableAndShowsFailureMessage() {
        final InGameViewModel viewModel = new InGameViewModel();
        final InGameState state = new InGameState();
        state.setLocalPlayerId("alice");
        state.setActivePlayerId("alice");
        state.setCurrentPlayerHand(List.of(new NumberCard(CardColor.BLUE, 6)));
        viewModel.setState(state);

        new PlayCardPresenter(new ViewManagerModel(), viewModel).prepareFailView("That card cannot be played.");

        assertEquals("alice", viewModel.getState().getLocalPlayerId());
        assertEquals(1, viewModel.getState().getCurrentPlayerHand().size());
        assertEquals("That card cannot be played.", viewModel.getState().getStatusMessage());
        assertFalse(viewModel.getState().isGameFinished());
    }

    @Test
    void successfulPlayLoadsRealGameIntoViewModel() {
        final NumberCard alicePlayableCard = new NumberCard(CardColor.RED, 7);
        final NumberCard aliceRemainingCard = new NumberCard(CardColor.BLUE, 3);
        final Player alice = new Player("Alice", List.of(alicePlayableCard, aliceRemainingCard));
        final Player maya = new Player("Maya", List.of(
                new NumberCard(CardColor.YELLOW, 1), new NumberCard(CardColor.GREEN, 2)));
        final Player noah = new Player("Noah", List.of(new NumberCard(CardColor.BLUE, 5)));
        final Player ava = new Player("Ava", List.of(
                new NumberCard(CardColor.RED, 4), new NumberCard(CardColor.YELLOW, 6),
                new NumberCard(CardColor.GREEN, 8)));
        final Deck drawPile = new Deck();
        for (int cardNumber = 0; cardNumber < 24; cardNumber++) {
            drawPile.addCard(new NumberCard(CardColor.BLUE, cardNumber % 10));
        }
        final Game game = new Game(new gameSetting(3, 7), List.of(alice, maya, noah, ava),
                drawPile, new NumberCard(CardColor.RED, 1), CardColor.RED);
        final InMemoryGameDataAccessObject gameDataAccess = new InMemoryGameDataAccessObject();
        gameDataAccess.saveGame(game);

        final InGameViewModel viewModel = new InGameViewModel();
        CardPlayService cardPlayService = new CardPlayService();
        BotTurnsInputBoundary botTurns = new BotTurnsInteractor(cardPlayService);
        final PlayCardInteractor interactor = new PlayCardInteractor(gameDataAccess,
                new PlayCardPresenter(new ViewManagerModel(), viewModel), cardPlayService, botTurns);

        interactor.execute(new PlayCardInputData("Alice", 0));

        final InGameState state = viewModel.getState();
        assertEquals("Alice", state.getLocalPlayerId());
        assertEquals("Alice", state.getActivePlayerId());
        assertEquals(List.of(aliceRemainingCard), state.getCurrentPlayerHand());
        assertTrue(state.isDeclareUnoVisible());
        assertSame(alicePlayableCard, state.getTopDiscardCard());
        assertEquals(24, state.getDrawPileCount());
        assertEquals(Direction.CLOCKWISE, state.getCurrentDirection());
        assertEquals("Card played.", state.getStatusMessage());
        assertFalse(state.isGameFinished());

        assertEquals(3, state.getOtherPlayers().size());
        assertEquals("Maya", state.getOtherPlayers().get(0).getPlayerId());
        assertEquals(2, state.getOtherPlayers().get(0).getHandSize());
        assertEquals("Noah", state.getOtherPlayers().get(1).getPlayerId());
        assertEquals(1, state.getOtherPlayers().get(1).getHandSize());
        assertEquals("Ava", state.getOtherPlayers().get(2).getPlayerId());
        assertEquals(3, state.getOtherPlayers().get(2).getHandSize());
    }
}
