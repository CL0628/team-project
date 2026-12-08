package interactorUnitTests;

import entity.BotPlayer;
import entity.Deck;
import entity.DeckFactory;
import entity.Direction;
import entity.Game;
import entity.GameFactory;
import entity.Player;
import entity.PlayerFactory;
import entity.card.Card;
import entity.card.CardColor;
import entity.card.NumberCard;
import entity.card.WildCard;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import usecase.ingame.InGameSnapshot;
import usecase.ingame.PlayerSnapshot;
import usecase.startgame.StartGameInputData;
import usecase.startgame.StartGameInteractor;
import usecase.startgame.StartGameOutputBoundary;
import usecase.startgame.StartGameOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StartGameInteractorTest {

    private static final String PLAYER_ID = "alice";
    private final List<Game> savedGames = new ArrayList<>();
    private final RecordingPresenter presenter = new RecordingPresenter();

    @Test
    void startsStandardGameAndPublishesInitialTable() {
        startGame(new DeckFactory(), 7);

        final Game game = assertGameStarted();
        final List<Player> players = game.getPlayers();
        assertEquals(4, players.size());
        final Player human = players.get(0);
        assertEquals(PLAYER_ID, human.getId());
        assertFalse(human instanceof BotPlayer);
        for (Player opponent : players.subList(1, players.size())) {
            assertInstanceOf(BotPlayer.class, opponent);
        }
        assertEquals(3, game.getSettings().getNumBots());
        assertEquals(7, game.getSettings().getCardsDealt());
        assertHandSizes(game, 7);
        assertSame(human, game.getCurrentPlayer());
        assertEquals(Direction.CLOCKWISE, game.getDirection());
        assertEquals(1, game.getDiscardPile().size());
        assertEquals(79, game.getDrawPile().size());
        assertFalse(game.isFinished());
        assertNull(game.getWinnerId());
        assertNull(game.getPendingUnoPlayer());

        final InGameSnapshot snapshot = presenter.successes.get(0).getInGameSnapshot();
        assertEquals(game.getGameId(), snapshot.getGameId());
        assertEquals(PLAYER_ID, snapshot.getLocalPlayerId());
        assertEquals(PLAYER_ID, snapshot.getActivePlayerId());
        assertEquals(human.getHand(), snapshot.getLocalPlayerHand());
        assertSame(game.getTopDiscard(), snapshot.getTopDiscardCard());
        assertEquals(79, snapshot.getDrawPileCount());
        assertEquals(Direction.CLOCKWISE, snapshot.getCurrentDirection());
        assertEquals(game.getCurrentColor(), snapshot.getCurrentColor());
        assertFalse(snapshot.isGameFinished());
        assertNull(snapshot.getWinnerId());
        assertFalse(snapshot.isDeclareUnoVisible());
        assertNull(snapshot.getUnoWindowId());
        assertEquals(3, snapshot.getOpponents().size());
        for (int i = 0; i < snapshot.getOpponents().size(); i++) {
            final PlayerSnapshot opponent = snapshot.getOpponents().get(i);
            assertEquals(players.get(i + 1).getId(), opponent.getPlayerId());
            assertEquals(7, opponent.getHandSize());
            assertFalse(opponent.isUnoDeclared());
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {4, 10})
    void acceptsHandSizeAtEitherLimit(int cardsDealt) {
        startGame(new DeckFactory(), cardsDealt);

        final Game game = assertGameStarted();
        assertEquals(cardsDealt, game.getSettings().getCardsDealt());
        assertHandSizes(game, cardsDealt);
        assertEquals(cardsDealt, presenter.successes.get(0).getInGameSnapshot().getLocalPlayerHand().size());
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 11})
    void rejectsHandSizeOutsideSupportedRange(int cardsDealt) {
        startGame(new DeckFactory(), cardsDealt);

        assertGameRejected();
        assertFalse(presenter.failures.get(0).isBlank());
    }

    @Test
    void rejectsDeckWithEnoughCardsForHandsButNoDiscard() {
        final Deck deck = new Deck();
        addHandCards(deck, 16);

        startGame(factoryFor(deck), 4);

        assertGameRejected();
        assertEquals("There are not enough cards to start this game.", presenter.failures.get(0));
        assertEquals(16, deck.size());
    }

    @Test
    void acceptsDeckWithExactlyEnoughCardsForHandsAndDiscard() {
        final Deck deck = new Deck();
        addHandCards(deck, 17);

        startGame(factoryFor(deck), 4);

        final Game game = assertGameStarted();
        assertHandSizes(game, 4);
        assertEquals(1, game.getDiscardPile().size());
        assertEquals(0, game.getDrawPile().size());
        assertEquals(0, presenter.successes.get(0).getInGameSnapshot().getDrawPileCount());
    }

    @ParameterizedTest
    @MethodSource("initialDiscards")
    void setsInitialColorFromDiscard(Card firstDiscard, CardColor expectedColor) {
        final Deck deck = new FixedOrderDeck();
        // The deck draws from the end, so the first card added is drawn after the four hands.
        deck.addCard(firstDiscard);
        addHandCards(deck, 16);

        startGame(factoryFor(deck), 4);

        final Game game = assertGameStarted();
        final InGameSnapshot snapshot = presenter.successes.get(0).getInGameSnapshot();
        assertSame(firstDiscard, game.getTopDiscard());
        assertSame(firstDiscard, snapshot.getTopDiscardCard());
        assertEquals(expectedColor, game.getCurrentColor());
        assertEquals(expectedColor, snapshot.getCurrentColor());
    }

    private static Stream<Arguments> initialDiscards() {
        return Stream.of(
                Arguments.of(new NumberCard(CardColor.BLUE, 2), CardColor.BLUE),
                Arguments.of(new WildCard(), CardColor.RED));
    }

    private void startGame(DeckFactory deckFactory, int cardsDealt) {
        final StartGameInteractor interactor = new StartGameInteractor(savedGames::add,
                presenter, deckFactory, new PlayerFactory(), new GameFactory());
        interactor.execute(new StartGameInputData(PLAYER_ID, cardsDealt));
    }

    private Game assertGameStarted() {
        assertTrue(presenter.failures.isEmpty(), () -> "Unexpected failures: " + presenter.failures);
        assertEquals(1, presenter.successes.size());
        assertEquals(1, savedGames.size());
        return savedGames.get(0);
    }

    private void assertGameRejected() {
        assertTrue(presenter.successes.isEmpty());
        assertTrue(savedGames.isEmpty());
        assertEquals(1, presenter.failures.size());
    }

    private static void assertHandSizes(Game game, int expectedSize) {
        for (Player player : game.getPlayers()) {
            assertEquals(expectedSize, player.getHand().size(), player.getId());
        }
    }

    private static void addHandCards(Deck deck, int count) {
        for (int i = 0; i < count; i++) {
            deck.addCard(new NumberCard(CardColor.GREEN, i % 10));
        }
    }

    private static DeckFactory factoryFor(Deck deck) {
        return new DeckFactory() {
            @Override
            public Deck createStandardDeck() {
                return deck;
            }
        };
    }

    private static final class FixedOrderDeck extends Deck {
        @Override
        public void shuffle() {
            // Preserve the arranged order so the starting discard is deterministic.
        }
    }

    private static final class RecordingPresenter implements StartGameOutputBoundary {
        private final List<StartGameOutputData> successes = new ArrayList<>();
        private final List<String> failures = new ArrayList<>();

        @Override
        public void prepareSuccessView(StartGameOutputData outputData) {
            successes.add(outputData);
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failures.add(errorMessage);
        }
    }
}
