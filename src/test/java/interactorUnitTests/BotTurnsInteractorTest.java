package interactorUnitTests;

import entity.BotPlayer;
import entity.Deck;
import entity.Game;
import entity.GameSetting;
import entity.Player;
import entity.card.Card;
import entity.card.CardColor;
import entity.card.DrawTwoCard;
import entity.card.NumberCard;
import entity.card.WildCard;
import entity.card.WildDrawFourCard;
import java.util.List;
import org.junit.jupiter.api.Test;
import usecase.botturns.BotTurnsDataAccessInterface;
import usecase.botturns.BotTurnsInputData;
import usecase.botturns.BotTurnsInteractor;
import usecase.botturns.BotTurnsOutputBoundary;
import usecase.ingame.CardPlayService;
import usecase.ingame.InGameSnapshot;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests individual bot turns using a fake DAO and recording presenter.
 */
public class BotTurnsInteractorTest {

    private final FakeDataAccess dao = new FakeDataAccess();
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final BotTurnsInteractor interactor = new BotTurnsInteractor(
            dao, presenter, new CardPlayService());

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
        dao.game = game;
        return game;
    }

    private BotTurnsInputData request(Game game) {
        return new BotTurnsInputData(game.getGameId(), "alice", "bot1");
    }

    private List<Card> playableHand() {
        return List.of(new NumberCard(CardColor.BLUE, 8),
                new NumberCard(CardColor.RED, 3));
    }

    @Test
    void playsFirstLegalCardAndExecutesOnlyOneBotTurn() {
        final List<Card> hand = playableHand();
        final Game game = createGame(hand);

        interactor.execute(request(game));

        assertEquals(List.of(hand.get(0)), game.getPlayers().get(1).getHand());
        assertSame(hand.get(1), game.getTopDiscard());
        assertEquals("bot2", game.getCurrentPlayer().getId());
        assertEquals(2, game.getPlayers().get(2).getHand().size());
        assertEquals(8, game.getDrawPile().size());
        assertTrue(game.getPlayers().get(1).hasDeclaredUno());
        assertEquals("bot1 played a card.", presenter.message);
        assertEquals("alice", presenter.snapshot.getLocalPlayerId());
        assertEquals("bot2", presenter.snapshot.getActivePlayerId());
        assertEquals(1, presenter.snapshot.getOpponents().get(0).getHandSize());
        assertTrue(presenter.snapshot.getOpponents().get(0).isUnoDeclared());
        assertSaved(game);
    }

    @Test
    void drawsOneAndEndsTurnWhenNoCardIsPlayable() {
        final Game game = createGame(List.of(new NumberCard(CardColor.BLUE, 8)));

        interactor.execute(request(game));

        assertEquals(2, game.getPlayers().get(1).getHand().size());
        assertEquals(7, game.getDrawPile().size());
        assertEquals("bot2", game.getCurrentPlayer().getId());
        assertEquals("bot1 drew 1 cards.", presenter.message);
        assertSaved(game);
    }

    @Test
    void drawsFullStackedPenaltyAndClearsItWhenUnableToStack() {
        final Game game = createGame(List.of(new NumberCard(CardColor.BLUE, 8)));
        game.addToDiscardPile(new WildDrawFourCard());
        game.stackDrawTwo();
        game.stackDrawFour();

        interactor.execute(request(game));

        assertEquals(7, game.getPlayers().get(1).getHand().size());
        assertEquals(2, game.getDrawPile().size());
        assertEquals(0, game.getPendingDrawCount());
        assertEquals("bot2", game.getCurrentPlayer().getId());
        assertEquals("bot1 drew 6 cards.", presenter.message);
        assertSaved(game);
    }

    @Test
    void stacksDrawTwoInsteadOfDrawingPenalty() {
        final Card drawTwo = new DrawTwoCard(CardColor.BLUE);
        final Game game = createGame(List.of(drawTwo, new NumberCard(CardColor.GREEN, 8)));
        game.addToDiscardPile(new DrawTwoCard(CardColor.RED));
        game.stackDrawTwo();

        interactor.execute(request(game));

        assertSame(drawTwo, game.getTopDiscard());
        assertEquals(4, game.getPendingDrawCount());
        assertEquals(8, game.getDrawPile().size());
        assertEquals("bot2", game.getCurrentPlayer().getId());
        assertSaved(game);
    }

    @Test
    void stacksDrawFourAndChoosesColourFromHand() {
        final Card drawFour = new WildDrawFourCard();
        final Game game = createGame(List.of(drawFour,
                new NumberCard(CardColor.BLUE, 1), new NumberCard(CardColor.BLUE, 2)));
        game.addToDiscardPile(new WildDrawFourCard());
        game.stackDrawFour();

        interactor.execute(request(game));

        assertSame(drawFour, game.getTopDiscard());
        assertEquals(8, game.getPendingDrawCount());
        assertEquals(CardColor.BLUE, game.getCurrentColor());
        assertEquals(8, game.getDrawPile().size());
        assertSaved(game);
    }

    @Test
    void wildChoosesMostCommonColourAndPublishesIt() {
        final Game game = createGame(List.of(new WildCard(),
                new NumberCard(CardColor.BLUE, 1), new NumberCard(CardColor.BLUE, 2),
                new NumberCard(CardColor.GREEN, 3)));

        interactor.execute(request(game));

        assertEquals(CardColor.BLUE, game.getCurrentColor());
        assertEquals(CardColor.BLUE, presenter.snapshot.getCurrentColor());
        assertEquals(3, game.getPlayers().get(1).getHand().size());
        assertFalse(game.getPlayers().get(1).hasDeclaredUno());
        assertSaved(game);
    }

    @Test
    void lastCardRecordsWinnerAndDoesNotAdvanceTurn() {
        final Game game = createGame(List.of(new NumberCard(CardColor.RED, 3)));

        interactor.execute(request(game));

        assertTrue(game.isFinished());
        assertEquals("bot1", game.getWinnerId());
        assertEquals("bot1", game.getCurrentPlayer().getId());
        assertTrue(presenter.snapshot.isGameFinished());
        assertEquals("bot1", presenter.snapshot.getWinnerId());
        assertSaved(game);
    }

    @Test
    void ignoresNullInput() {
        interactor.execute(null);
        assertIgnored();
    }

    @Test
    void ignoresMissingGame() {
        interactor.execute(new BotTurnsInputData("missing", "alice", "bot1"));
        assertIgnored();
    }

    @Test
    void ignoresFinishedGame() {
        final Game game = createGame(playableHand());
        game.getCurrentPlayer().playCard(1);
        game.getCurrentPlayer().playCard(0);
        game.checkForWinner();

        interactor.execute(request(game));

        assertIgnored();
        assertEquals(8, game.getDrawPile().size());
    }

    @Test
    void pausesForPendingUnoWindow() {
        final Game game = createGame(playableHand());
        game.openUnoWindow(game.getPlayers().get(0));
        final String windowId = game.getUnoWindowId();

        interactor.execute(request(game));

        assertIgnored();
        assertEquals(windowId, game.getUnoWindowId());
        assertEquals(2, game.getCurrentPlayer().getHand().size());
    }

    @Test
    void ignoresCallbackForAnotherGame() {
        final Game game = createGame(playableHand());

        interactor.execute(new BotTurnsInputData("old-game", "alice", "bot1"));

        assertIgnored();
        assertEquals("bot1", game.getCurrentPlayer().getId());
    }

    @Test
    void ignoresCallbackForUnexpectedPlayer() {
        final Game game = createGame(playableHand());

        interactor.execute(new BotTurnsInputData(game.getGameId(), "alice", "bot2"));

        assertIgnored();
        assertEquals(2, game.getCurrentPlayer().getHand().size());
    }

    @Test
    void doesNothingOnHumanTurn() {
        final Game game = createGame(playableHand());
        game.advanceTurn();
        game.advanceTurn();

        interactor.execute(new BotTurnsInputData(game.getGameId(), "alice", "alice"));

        assertIgnored();
        assertEquals("alice", game.getCurrentPlayer().getId());
    }

    @Test
    void repeatedCallbackCannotMakePreviousBotActTwice() {
        final Game game = createGame(playableHand());
        final BotTurnsInputData input = request(game);
        interactor.execute(input);
        final InGameSnapshot snapshot = presenter.snapshot;

        interactor.execute(input);

        assertEquals(1, dao.saves);
        assertEquals(1, presenter.calls);
        assertSame(snapshot, presenter.snapshot);
        assertEquals("bot2", game.getCurrentPlayer().getId());
    }

    private void assertSaved(Game game) {
        assertEquals(1, dao.saves);
        assertSame(game, dao.savedGame);
        assertNotNull(presenter.snapshot);
        assertNull(presenter.error);
        assertEquals(1, presenter.calls);
    }

    private void assertIgnored() {
        assertEquals(0, dao.saves);
        assertEquals(0, presenter.calls);
        assertNull(presenter.snapshot);
        assertNull(presenter.error);
    }

    private static class FakeDataAccess implements BotTurnsDataAccessInterface {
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

    private static class RecordingPresenter implements BotTurnsOutputBoundary {
        private InGameSnapshot snapshot;
        private String message;
        private String error;
        private int calls;

        @Override
        public void prepareSuccessView(InGameSnapshot result, String statusMessage) {
            snapshot = result;
            message = statusMessage;
            calls++;
        }

        @Override
        public void prepareFailView(String statusMessage) {
            error = statusMessage;
            calls++;
        }
    }
}
