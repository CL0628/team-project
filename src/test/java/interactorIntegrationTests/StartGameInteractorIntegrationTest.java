package interactorIntegrationTests;

import dataaccess.InMemoryGameDataAccessObject;
import entity.DeckFactory;
import entity.Game;
import entity.GameFactory;
import entity.PlayerFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.ingame.InGameState;
import interface_adapter.ingame.InGameViewModel;
import interface_adapter.ingame.PlayerViewModel;
import interface_adapter.lobby.LobbyViewModel;
import interface_adapter.startgame.StartGameController;
import interface_adapter.startgame.StartGamePresenter;
import org.junit.jupiter.api.Test;
import usecase.startgame.StartGameInteractor;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class StartGameInteractorIntegrationTest {

    @Test
    void startingFromLobbyStoresGameAndOpensInGameView() {
        final InMemoryGameDataAccessObject gameDataAccess = new InMemoryGameDataAccessObject();
        final InGameViewModel inGameViewModel = new InGameViewModel();
        final ViewManagerModel viewManagerModel = new ViewManagerModel();
        viewManagerModel.setState(LobbyViewModel.VIEW_NAME);
        final List<String> announcedViews = new ArrayList<>();
        viewManagerModel.addListener(() -> announcedViews.add(viewManagerModel.getCurrentViewName()));

        final StartGamePresenter presenter = new StartGamePresenter(viewManagerModel, inGameViewModel);
        final StartGameInteractor interactor = new StartGameInteractor(gameDataAccess, presenter,
                new DeckFactory(), new PlayerFactory(), new GameFactory());
        final StartGameController controller = new StartGameController(interactor);

        controller.execute("alice", 7);

        final Game game = gameDataAccess.getCurrentGame();
        assertNotNull(game);
        assertEquals("alice", game.getCurrentPlayer().getId());

        final InGameState table = inGameViewModel.getState();
        assertEquals(game.getGameId(), table.getGameId());
        assertEquals("alice", table.getLocalPlayerId());
        assertEquals("alice", table.getActivePlayerId());
        assertEquals(7, table.getCurrentPlayerHand().size());
        assertEquals(game.getCurrentPlayer().getHand(), table.getCurrentPlayerHand());
        assertEquals(3, table.getOtherPlayers().size());
        for (int i = 0; i < table.getOtherPlayers().size(); i++) {
            final PlayerViewModel opponent = table.getOtherPlayers().get(i);
            assertEquals(game.getPlayers().get(i + 1).getId(), opponent.getPlayerId());
            assertEquals(7, opponent.getHandSize());
        }
        assertSame(game.getTopDiscard(), table.getTopDiscardCard());

        assertEquals(InGameViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());
        assertEquals(List.of(InGameViewModel.VIEW_NAME), announcedViews);
    }
}
