package playcard;

import entity.Deck;
import entity.Direction;
import entity.Game;
import entity.GameSetting;
import entity.Player;
import entity.card.Card;
import entity.card.CardColor;
import entity.card.ColoredCard;
import entity.card.DrawTwoCard;
import entity.card.NumberCard;
import entity.card.ReverseCard;
import entity.card.SkipCard;
import entity.card.WildCard;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import usecase.ingame.CardPlayService;
import usecase.ingame.InGameSnapshot;
import usecase.ingame.PlayerSnapshot;
import usecase.playcard.PlayCardDataAccessInterface;
import usecase.playcard.PlayCardInputData;
import usecase.playcard.PlayCardInteractor;
import usecase.playcard.PlayCardOutputBoundary;
import usecase.playcard.PlayCardOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayCardInteractorTest {

    private static final String ALICE = "alice";
    private static final String BOB = "bob";
    private static final String CAROL = "carol";

    private final TestGameDataAccess dataAccess = new TestGameDataAccess();
    private final RecordingPresenter presenter = new RecordingPresenter();

    @Test
    void playsMatchingColorAndPublishesUpdatedTable() {
        final Card playedCard = new NumberCard(CardColor.RED, 1);
        final List<Card> remainingHand = List.of(new NumberCard(CardColor.BLUE, 3),
                new NumberCard(CardColor.YELLOW, 5));
        final Game game = gameWith(new NumberCard(CardColor.RED, 2),
                List.of(remainingHand.get(0), playedCard, remainingHand.get(1)));
        game.getDrawPile().addCard(new NumberCard(CardColor.GREEN, 6));

        interactorFor(game).execute(new PlayCardInputData(ALICE, 1, null));

        final PlayCardOutputData output = assertSuccessfulPlay(game);
        assertSame(playedCard, game.getTopDiscard());
        assertEquals(remainingHand, game.getPlayers().get(0).getHand());
        assertSame(playedCard, output.getPlayedCard());
        assertEquals(remainingHand, output.getUpdatedHand());
        assertEquals(BOB, output.getNextPlayerId());
        assertEquals(CardColor.RED, output.getCurrentColor());
        assertNull(output.getEffectMessage());
        assertFalse(output.isGameFinished());
        assertNull(output.getWinnerId());
        assertNull(game.getPendingUnoPlayer());

        final InGameSnapshot snapshot = output.getInGameSnapshot();
        assertSame(playedCard, snapshot.getTopDiscardCard());
        assertEquals(remainingHand, snapshot.getLocalPlayerHand());
        assertEquals(ALICE, snapshot.getLocalPlayerId());
        assertEquals(BOB, snapshot.getActivePlayerId());
        assertEquals(CardColor.RED, snapshot.getCurrentColor());
        assertEquals(1, snapshot.getDrawPileCount());
        assertEquals(game.getGameId(), snapshot.getGameId());
        assertFalse(snapshot.isDeclareUnoVisible());
        assertNull(snapshot.getUnoWindowId());

        assertEquals(1, snapshot.getOpponents().size());
        final PlayerSnapshot opponent = snapshot.getOpponents().get(0);
        assertEquals(BOB, opponent.getPlayerId());
        assertEquals(1, opponent.getHandSize());
    }

    @Test
    void playsMatchingNumberAcrossColors() {
        final Card playedCard = new NumberCard(CardColor.BLUE, 2);
        final Card remainingCard = new NumberCard(CardColor.GREEN, 3);
        final Game game = gameWith(new NumberCard(CardColor.RED, 2),
                List.of(playedCard, remainingCard));

        interactorFor(game).execute(new PlayCardInputData(ALICE, 0, null));

        final PlayCardOutputData output = assertSuccessfulPlay(game);
        assertSame(playedCard, output.getPlayedCard());
        assertEquals(List.of(remainingCard), output.getUpdatedHand());
        assertEquals(CardColor.BLUE, output.getCurrentColor());
    }

    @Test
    void reverseChangesDirectionBeforeAdvancing() {
        final Card reverse = new ReverseCard(CardColor.BLUE);
        final Game game = gameWith(new ReverseCard(CardColor.RED),
                List.of(reverse, new NumberCard(CardColor.YELLOW, 1)),
                new Player(CAROL, List.of(new NumberCard(CardColor.RED, 3))));

        interactorFor(game).execute(new PlayCardInputData(ALICE, 0, null));

        final PlayCardOutputData output = assertSuccessfulPlay(game);
        assertSame(reverse, output.getPlayedCard());
        assertEquals(CAROL, output.getNextPlayerId());
        assertEquals(CAROL, game.getCurrentPlayer().getId());
        assertEquals(Direction.ANTICLOCKWISE, game.getDirection());
        assertEquals(Direction.ANTICLOCKWISE, output.getInGameSnapshot().getCurrentDirection());
    }

    @Test
    void skipPassesOverTheNextPlayer() {
        final Card skip = new SkipCard(CardColor.BLUE);
        final Game game = gameWith(new SkipCard(CardColor.RED),
                List.of(skip, new NumberCard(CardColor.YELLOW, 1)),
                new Player(CAROL, List.of(new NumberCard(CardColor.RED, 3))));

        interactorFor(game).execute(new PlayCardInputData(ALICE, 0, null));

        final PlayCardOutputData output = assertSuccessfulPlay(game);
        assertSame(skip, output.getPlayedCard());
        assertEquals(CAROL, output.getNextPlayerId());
        assertEquals(CAROL, game.getCurrentPlayer().getId());
    }

    @Test
    void wildSetsTheChosenColor() {
        final Card wild = new WildCard();
        final Game game = gameWith(new SkipCard(CardColor.RED),
                List.of(wild, new NumberCard(CardColor.YELLOW, 1)));

        interactorFor(game).execute(new PlayCardInputData(ALICE, 0, CardColor.BLUE));

        final PlayCardOutputData output = assertSuccessfulPlay(game);
        assertSame(wild, output.getPlayedCard());
        assertEquals(CardColor.BLUE, game.getCurrentColor());
        assertEquals(CardColor.BLUE, output.getCurrentColor());
        assertEquals(CardColor.BLUE, output.getInGameSnapshot().getCurrentColor());
    }

    @Test
    void drawTwoAddsAPendingPenalty() {
        final Card drawTwo = new DrawTwoCard(CardColor.RED);
        final Game game = gameWith(new NumberCard(CardColor.RED, 4),
                List.of(drawTwo, new NumberCard(CardColor.YELLOW, 1)));
        game.getDrawPile().addCard(new NumberCard(CardColor.GREEN, 5));
        game.getDrawPile().addCard(new NumberCard(CardColor.BLUE, 6));
        final Player bob = game.getPlayers().get(1);
        final List<Card> bobHand = bob.getHand();

        interactorFor(game).execute(new PlayCardInputData(ALICE, 0, null));

        final PlayCardOutputData output = assertSuccessfulPlay(game);
        assertSame(drawTwo, output.getPlayedCard());
        assertEquals(BOB, output.getNextPlayerId());
        assertEquals(2, game.getPendingDrawCount());
        assertEquals(bobHand, bob.getHand());
        assertEquals(2, game.getDrawPile().size());
    }

    @Test
    void opensUnoWindowForActingPlayerAfterTurnAdvances() {
        final Card remainingCard = new NumberCard(CardColor.BLUE, 3);
        final Game game = gameWith(new NumberCard(CardColor.RED, 2),
                List.of(new NumberCard(CardColor.RED, 1), remainingCard));
        final Player alice = game.getCurrentPlayer();

        interactorFor(game).execute(new PlayCardInputData(ALICE, 0, null));

        final PlayCardOutputData output = assertSuccessfulPlay(game);
        assertEquals(BOB, game.getCurrentPlayer().getId());
        assertSame(alice, game.getPendingUnoPlayer());
        assertNotNull(game.getUnoWindowId());
        final InGameSnapshot snapshot = output.getInGameSnapshot();
        assertEquals(ALICE, snapshot.getLocalPlayerId());
        assertEquals(BOB, snapshot.getActivePlayerId());
        assertEquals(List.of(remainingCard), snapshot.getLocalPlayerHand());
        assertTrue(snapshot.isDeclareUnoVisible());
        assertEquals(game.getUnoWindowId(), snapshot.getUnoWindowId());
    }

    @Test
    void lastCardFinishesGameAndReportsWinner() {
        final Card lastCard = new NumberCard(CardColor.RED, 1);
        final Game game = gameWith(new NumberCard(CardColor.RED, 2), List.of(lastCard));

        interactorFor(game).execute(new PlayCardInputData(ALICE, 0, null));

        final PlayCardOutputData output = assertSuccessfulPlay(game);
        assertTrue(game.isFinished());
        assertEquals(ALICE, game.getWinnerId());
        assertEquals(ALICE, game.getCurrentPlayer().getId());
        assertNull(game.getPendingUnoPlayer());
        assertSame(lastCard, output.getPlayedCard());
        assertEquals(List.of(), output.getUpdatedHand());
        assertTrue(output.isGameFinished());
        assertEquals(ALICE, output.getWinnerId());
        assertEquals(ALICE, output.getNextPlayerId());

        final InGameSnapshot snapshot = output.getInGameSnapshot();
        assertTrue(snapshot.isGameFinished());
        assertEquals(ALICE, snapshot.getWinnerId());
        assertFalse(snapshot.isDeclareUnoVisible());
        assertNull(snapshot.getUnoWindowId());
    }

    @Test
    void rejectsPlayWhenThereIsNoActiveGame() {
        interactorFor(null).execute(new PlayCardInputData(ALICE, 0, null));

        assertFailure("No active game.");
    }

    @Test
    void rejectsPlayWhileAnotherPlayersUnoWindowIsOpen() {
        final Game game = gameWith(new NumberCard(CardColor.RED, 2),
                List.of(new NumberCard(CardColor.RED, 1)));
        final Player bob = game.getPlayers().get(1);
        game.openUnoWindow(bob);
        final String unoWindowId = game.getUnoWindowId();

        assertRejectedPlay(game, new PlayCardInputData(ALICE, 0, null),
                "Please declare UNO or wait for the five-second window to end.");

        assertSame(bob, game.getPendingUnoPlayer());
        assertEquals(unoWindowId, game.getUnoWindowId());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 1})
    void rejectsIndexOutsideHand(int index) {
        final Game game = gameWith(new NumberCard(CardColor.RED, 2),
                List.of(new NumberCard(CardColor.RED, 1)));

        assertRejectedPlay(game, new PlayCardInputData(ALICE, index, null),
                "Choose a card from your hand.");
    }

    @Test
    void rejectsPlayOutOfTurn() {
        final Game game = gameWith(new NumberCard(CardColor.RED, 2),
                List.of(new NumberCard(CardColor.RED, 1)));

        assertRejectedPlay(game, new PlayCardInputData(BOB, 0, null),
                "It is not this player's turn.");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("unplayableCards")
    void rejectsUnplayableCard(String scenario, ColoredCard discard, Card selectedCard) {
        final Game game = gameWith(discard, List.of(selectedCard));

        assertRejectedPlay(game, new PlayCardInputData(ALICE, 0, null),
                "That card cannot be played.");
    }

    private static Stream<Arguments> unplayableCards() {
        return Stream.of(
                Arguments.of("number card versus action card of a different color",
                        new SkipCard(CardColor.RED), new NumberCard(CardColor.BLUE, 1)),
                Arguments.of("number card with different number and color",
                        new NumberCard(CardColor.RED, 2), new NumberCard(CardColor.BLUE, 1)),
                Arguments.of("reverse versus skip of a different color",
                        new SkipCard(CardColor.RED), new ReverseCard(CardColor.BLUE)),
                Arguments.of("skip versus reverse of a different color",
                        new ReverseCard(CardColor.RED), new SkipCard(CardColor.BLUE)),
                Arguments.of("draw two versus number card of a different color",
                        new NumberCard(CardColor.RED, 4), new DrawTwoCard(CardColor.BLUE)),
                Arguments.of("draw two versus reverse of a different color",
                        new ReverseCard(CardColor.RED), new DrawTwoCard(CardColor.BLUE)));
    }

    @Test
    void rejectsWildWithoutChosenColorBeforeChangingGame() {
        final Card wild = new WildCard();
        final ColoredCard initialDiscard = new NumberCard(CardColor.RED, 2);
        final Game game = gameWith(initialDiscard, List.of(wild));
        final Player alice = game.getCurrentPlayer();
        final PlayCardInteractor interactor = interactorFor(game);

        final IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> interactor.execute(new PlayCardInputData(ALICE, 0, null)));

        assertEquals("Choose a colour for the wild card.", error.getMessage());
        assertEquals(0, dataAccess.saveCount);
        assertTrue(presenter.successes.isEmpty());
        assertTrue(presenter.failures.isEmpty());
        assertSame(alice, game.getCurrentPlayer());
        assertEquals(List.of(wild), alice.getHand());
        assertEquals(List.of(initialDiscard), game.getDiscardPile());
        assertEquals(CardColor.RED, game.getCurrentColor());
        assertFalse(game.isFinished());
    }

    private Game gameWith(ColoredCard discard, List<Card> aliceHand, Player... otherPlayers) {
        final List<Player> players = new ArrayList<>();
        players.add(new Player(ALICE, aliceHand));
        players.add(new Player(BOB, List.of(new NumberCard(CardColor.GREEN, 4))));
        players.addAll(List.of(otherPlayers));
        return new Game(new GameSetting(0, aliceHand.size()), players, new Deck(),
                discard, discard.getColor());
    }

    private PlayCardInteractor interactorFor(Game game) {
        dataAccess.currentGame = game;
        return new PlayCardInteractor(dataAccess, presenter, new CardPlayService());
    }

    private PlayCardOutputData assertSuccessfulPlay(Game game) {
        assertEquals(1, dataAccess.saveCount);
        assertSame(game, dataAccess.savedGame);
        assertTrue(presenter.failures.isEmpty(), () -> "Unexpected failures: " + presenter.failures);
        assertEquals(1, presenter.successes.size());
        return presenter.successes.get(0);
    }

    private void assertRejectedPlay(Game game, PlayCardInputData input, String expectedError) {
        final Player currentPlayer = game.getCurrentPlayer();
        final List<Card> hand = currentPlayer.getHand();
        final List<Card> discards = game.getDiscardPile();
        final Direction direction = game.getDirection();
        final CardColor color = game.getCurrentColor();

        interactorFor(game).execute(input);

        assertFailure(expectedError);
        assertSame(currentPlayer, game.getCurrentPlayer());
        assertEquals(hand, currentPlayer.getHand());
        assertEquals(discards, game.getDiscardPile());
        assertEquals(direction, game.getDirection());
        assertEquals(color, game.getCurrentColor());
    }

    private void assertFailure(String expectedError) {
        assertEquals(0, dataAccess.saveCount);
        assertTrue(presenter.successes.isEmpty());
        assertEquals(List.of(expectedError), presenter.failures);
    }

    private static class TestGameDataAccess implements PlayCardDataAccessInterface {
        private Game currentGame;
        private Game savedGame;
        private int saveCount;

        @Override
        public Game getCurrentGame() {
            return currentGame;
        }

        @Override
        public void saveGame(Game updatedGame) {
            savedGame = updatedGame;
            saveCount++;
        }
    }

    private static class RecordingPresenter implements PlayCardOutputBoundary {
        private final List<PlayCardOutputData> successes = new ArrayList<>();
        private final List<String> failures = new ArrayList<>();

        @Override
        public void prepareSuccessView(PlayCardOutputData outputData) {
            successes.add(outputData);
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failures.add(errorMessage);
        }
    }
}
