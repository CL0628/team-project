package usecase.completegame;

import entity.Deck;
import entity.Game;
import entity.GameSetting;
import entity.Player;
import entity.card.CardColor;
import entity.card.NumberCard;
import entity.playerData;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class CompleteGameInteractorTest {
    private static final String PLAYER_ID = "alice";

    @Test
    void restoresStatsAfterFailedSaveAndRecordsRetryOnlyOnce() {
        final playerData account = new playerData(PLAYER_ID, "test-password");
        account.setGamesPlayed(10);
        account.setGameWin(4);
        final Game game = finishedGame();
        final FailsFirstSave store = new FailsFirstSave(account);
        final RecordingPresenter presenter = new RecordingPresenter();
        final CompleteGameInteractor interactor =
                new CompleteGameInteractor(() -> game, store, () -> PLAYER_ID, presenter);

        interactor.execute();

        assertEquals(1, store.saveAttempts);
        assertEquals(1, presenter.failures);
        assertEquals(0, presenter.successes);
        assertEquals(10, account.getGamesPlayed());
        assertEquals(4, account.getGameWin());

        interactor.execute();

        assertEquals(2, store.saveAttempts);
        assertEquals(1, presenter.failures);
        assertEquals(1, presenter.successes);
        assertEquals(11, account.getGamesPlayed());
        assertEquals(5, account.getGameWin());
        assertNotNull(presenter.result);
        assertEquals(game.getGameId(), presenter.result.getGameId());
        assertEquals(PLAYER_ID, presenter.result.getWinnerId());
        assertTrue(presenter.result.hasPlayerWon());

        interactor.execute();

        assertEquals(2, store.saveAttempts, "An already recorded game must not be saved again");
        assertEquals(11, account.getGamesPlayed());
        assertEquals(5, account.getGameWin());
    }

    private static Game finishedGame() {
        final NumberCard firstDiscard = new NumberCard(CardColor.RED, 1);
        final Game game = new Game(new GameSetting(1, 4),
                List.of(new Player(PLAYER_ID, List.of()),
                        new Player("bot", List.of(new NumberCard(CardColor.RED, 2)))),
                new Deck(), firstDiscard, CardColor.RED);
        game.checkForWinner();
        return game;
    }

    private static final class FailsFirstSave implements CompleteGamePlayerDataAccessInterface {
        private final playerData account;
        private int saveAttempts;

        private FailsFirstSave(playerData account) {
            this.account = account;
        }

        @Override
        public playerData getPlayerData(String playerId) {
            return account.getId().equals(playerId) ? account : null;
        }

        @Override
        public void save(playerData player) {
            saveAttempts++;
            assertEquals(11, player.getGamesPlayed(), "Save must receive the updated games played");
            assertEquals(5, player.getGameWin(), "Save must receive the updated wins");
            if (saveAttempts == 1) {
                throw new IllegalStateException("Simulated storage failure");
            }
        }
    }

    private static final class RecordingPresenter implements CompleteGameOutputBoundary {
        private int failures;
        private int successes;
        private CompleteGameOutputData result;

        @Override
        public void prepareSuccessView(CompleteGameOutputData outputData) {
            successes++;
            result = outputData;
        }

        @Override
        public void prepareFailView(String message) {
            if (message == null || message.isBlank()) {
                fail("The failure should be reported with a message");
            }
            failures++;
        }
    }
}
