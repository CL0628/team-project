package interactorIntegrationTests;

import dataaccess.InMemoryGameDataAccessObject;
import entity.Deck;
import entity.Game;
import entity.GameSetting;
import entity.Player;
import entity.card.CardColor;
import entity.card.NumberCard;
import entity.card.WildCard;
import interface_adapter.ViewManagerModel;
import interface_adapter.ingame.InGameState;
import interface_adapter.ingame.InGameViewModel;
import interface_adapter.playcard.PlayCardController;
import interface_adapter.playcard.PlayCardPresenter;
import org.junit.jupiter.api.Test;
import usecase.ingame.CardPlayService;
import usecase.playcard.PlayCardInteractor;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayCardInteractorIntegrationTest {

    @Test
    void playingWildUpdatesActiveGameAndPublishesUnoWindow() {
        final WildCard wild = new WildCard();
        final NumberCard remainingCard = new NumberCard(CardColor.GREEN, 3);
        final Player alice = new Player("alice", List.of(remainingCard, wild));
        final Player bob = new Player("bob", List.of(new NumberCard(CardColor.RED, 4)));
        final Game game = new Game(new GameSetting(0, 2), List.of(alice, bob),
                new Deck(), new NumberCard(CardColor.RED, 1), CardColor.RED);
        final InMemoryGameDataAccessObject gameDataAccess = new InMemoryGameDataAccessObject();
        gameDataAccess.saveGame(game);

        final InGameViewModel inGameViewModel = new InGameViewModel();
        final List<InGameState> publishedStates = new ArrayList<>();
        inGameViewModel.addListener(() -> publishedStates.add(inGameViewModel.getState()));
        final PlayCardPresenter presenter = new PlayCardPresenter(new ViewManagerModel(), inGameViewModel);
        final PlayCardInteractor interactor = new PlayCardInteractor(gameDataAccess, presenter,
                new CardPlayService());
        final PlayCardController controller = new PlayCardController(interactor);

        controller.execute("alice", 1, CardColor.BLUE);

        final Game activeGame = gameDataAccess.getCurrentGame();
        assertSame(wild, activeGame.getTopDiscard());
        assertEquals(CardColor.BLUE, activeGame.getCurrentColor());
        assertSame(bob, activeGame.getCurrentPlayer());
        assertEquals(List.of(remainingCard), alice.getHand());
        assertSame(alice, activeGame.getPendingUnoPlayer());
        assertNotNull(activeGame.getUnoWindowId());

        assertEquals(1, publishedStates.size());
        final InGameState table = publishedStates.get(0);
        assertEquals(activeGame.getGameId(), table.getGameId());
        assertEquals("alice", table.getLocalPlayerId());
        assertEquals("bob", table.getActivePlayerId());
        assertEquals(List.of(remainingCard), table.getCurrentPlayerHand());
        assertSame(wild, table.getTopDiscardCard());
        assertEquals(CardColor.BLUE, table.getCurrentColor());
        assertTrue(table.isDeclareUnoVisible());
        assertEquals(activeGame.getUnoWindowId(), table.getUnoWindowId());
    }
}
