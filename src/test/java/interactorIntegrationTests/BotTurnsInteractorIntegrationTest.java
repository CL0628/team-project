package interactorIntegrationTests;

import dataaccess.InMemoryGameDataAccessObject;
import entity.BotPlayer;
import entity.Deck;
import entity.Game;
import entity.GameSetting;
import entity.Player;
import entity.card.Card;
import entity.card.CardColor;
import entity.card.NumberCard;
import entity.card.WildDrawFourCard;
import interfaceadapter.botturns.BotTurnsController;
import interfaceadapter.botturns.BotTurnsPresenter;
import interfaceadapter.ingame.InGameState;
import interfaceadapter.ingame.InGameViewModel;
import java.util.List;
import org.junit.jupiter.api.Test;
import usecase.botturns.BotTurnsInteractor;
import usecase.ingame.CardPlayService;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests bot turn requests through the real controller, game, DAO, presenter and view model.
 */
public class BotTurnsInteractorIntegrationTest {

    private final InMemoryGameDataAccessObject dao = new InMemoryGameDataAccessObject();
    private final InGameViewModel viewModel = new InGameViewModel();
    private final BotTurnsController controller = new BotTurnsController(new BotTurnsInteractor(
            dao, new BotTurnsPresenter(viewModel), new CardPlayService()));
    private int notifications;

    private Game createGame(List<Card> botHand) {
        final Deck deck = new Deck();
        for (int number = 0; number < 8; number++) {
            deck.addCard(new NumberCard(CardColor.YELLOW, number));
        }
        final Game game = new Game(new GameSetting(2, 2), List.of(
                new Player("alice", List.of(new NumberCard(CardColor.GREEN, 1))),
                new BotPlayer("bot1", botHand),
                new BotPlayer("bot2", List.of(new NumberCard(CardColor.RED, 7),
                        new NumberCard(CardColor.BLUE, 3)))),
                deck, new NumberCard(CardColor.RED, 5), CardColor.RED);
        game.advanceTurn();
        dao.saveGame(game);
        viewModel.addListener(() -> notifications++);
        return game;
    }

    @Test
    void eachRequestPublishesOneBotActionAndNextPlayer() {
        final Game game = createGame(List.of(new NumberCard(CardColor.RED, 3),
                new NumberCard(CardColor.BLUE, 8)));

        controller.execute(game.getGameId(), "alice", "bot1");

        assertEquals("bot2", game.getCurrentPlayer().getId());
        assertEquals("bot2", viewModel.getState().getActivePlayerId());
        assertEquals("alice", viewModel.getState().getLocalPlayerId());
        assertEquals(1, viewModel.getState().getCurrentPlayerHand().size());
        assertEquals(1, viewModel.getState().getOtherPlayers().get(0).getHandSize());
        assertEquals("bot1 played a card.", viewModel.getState().getStatusMessage());
        assertEquals(1, notifications);

        controller.execute(game.getGameId(), "alice", "bot2");

        assertEquals("alice", viewModel.getState().getActivePlayerId());
        assertEquals("bot2 played a card.", viewModel.getState().getStatusMessage());
        assertEquals(2, notifications);
    }

    @Test
    void penaltyDrawUpdatesOpponentCountAndStoredPenalty() {
        final Game game = createGame(List.of(new NumberCard(CardColor.BLUE, 8)));
        game.addToDiscardPile(new WildDrawFourCard());
        game.stackDrawFour();

        controller.execute(game.getGameId(), "alice", "bot1");

        assertEquals(0, dao.getCurrentGame().getPendingDrawCount());
        assertEquals(5, viewModel.getState().getOtherPlayers().get(0).getHandSize());
        assertEquals(4, viewModel.getState().getDrawPileCount());
        assertEquals("bot1 drew 4 cards.", viewModel.getState().getStatusMessage());
        assertEquals(1, notifications);
    }

    @Test
    void wildDrawFourPublishesChosenColourAndUpdatedDiscard() {
        final Card wild = new WildDrawFourCard();
        final Game game = createGame(List.of(wild,
                new NumberCard(CardColor.BLUE, 1), new NumberCard(CardColor.BLUE, 2)));

        controller.execute(game.getGameId(), "alice", "bot1");

        assertEquals(4, dao.getCurrentGame().getPendingDrawCount());
        assertEquals(CardColor.BLUE, viewModel.getState().getCurrentColor());
        assertSame(wild, viewModel.getState().getTopDiscardCard());
        assertEquals(1, notifications);
    }

    @Test
    void winningBotPublishesWinnerAndFinishedState() {
        final Game game = createGame(List.of(new NumberCard(CardColor.RED, 3)));

        controller.execute(game.getGameId(), "alice", "bot1");

        assertTrue(viewModel.getState().isGameFinished());
        assertEquals("bot1", viewModel.getState().getWinnerId());
        assertEquals(0, viewModel.getState().getOtherPlayers().get(0).getHandSize());
        assertEquals(1, notifications);
    }

    @Test
    void duplicateCallbackDoesNotReplacePublishedTableOrNotifyAgain() {
        final Game game = createGame(List.of(new NumberCard(CardColor.RED, 3),
                new NumberCard(CardColor.BLUE, 8)));
        controller.execute(game.getGameId(), "alice", "bot1");
        final InGameState state = viewModel.getState();

        controller.execute(game.getGameId(), "alice", "bot1");

        assertSame(state, viewModel.getState());
        assertEquals(1, notifications);
        assertEquals("bot2", game.getCurrentPlayer().getId());
    }

    @Test
    void unoWindowPausesBotWithoutPublishingChanges() {
        final Game game = createGame(List.of(new NumberCard(CardColor.RED, 3)));
        game.openUnoWindow(game.getPlayers().get(0));
        final InGameState state = viewModel.getState();

        controller.execute(game.getGameId(), "alice", "bot1");

        assertSame(state, viewModel.getState());
        assertEquals(0, notifications);
        assertEquals(1, game.getCurrentPlayer().getHand().size());
    }
}
