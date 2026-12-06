package usecase.startgame;

import entity.BotPlayer;
import entity.Deck;
import entity.DeckFactory;
import entity.Game;
import entity.GameFactory;
import entity.GameSetting;
import entity.Player;
import entity.PlayerFactory;
import entity.card.Card;
import entity.card.CardColor;
import entity.card.ColoredCard;
import java.util.ArrayList;
import java.util.List;
import usecase.ingame.InGameSnapshot;
import usecase.ingame.PlayerSnapshot;

/** Creates and publishes a fully initialized game against computer opponents. */
public class StartGameInteractor implements StartGameInputBoundary {

    private final StartGameDataAccessInterface gameDataAccessObject;
    private final StartGameOutputBoundary presenter;
    private final DeckFactory deckFactory;
    private final PlayerFactory playerFactory;
    private final GameFactory gameFactory;

    /**
     * Creates an interactor for starting a new UNO game.
     *
     * @param gameDataAccessObject the data access object that saves the new game as the active game
     * @param presenter the output boundary that receives the initial game state or an error message
     * @param deckFactory the factory that supplies the standard deck
     * @param playerFactory the factory that creates the human player and bot opponents
     * @param gameFactory the factory that creates the game from the settings, players,
     *                    and card piles
     */
    public StartGameInteractor(StartGameDataAccessInterface gameDataAccessObject,
                               StartGameOutputBoundary presenter,
                               DeckFactory deckFactory,
                               PlayerFactory playerFactory,
                               GameFactory gameFactory) {
        this.gameDataAccessObject = gameDataAccessObject;
        this.presenter = presenter;
        this.deckFactory = deckFactory;
        this.playerFactory = playerFactory;
        this.gameFactory = gameFactory;
    }

    @Override
    public void execute(StartGameInputData inputData) {
        // Validates default game settings.
        if (inputData.getNumBots() < 1 || inputData.getNumBots() > 3) {
            presenter.prepareFailView("A game must have between one and three bots.");
            return;
        }
        if (inputData.getCardsDealt() < 4 || inputData.getCardsDealt() > 10) {
            presenter.prepareFailView("Each player must be dealt at least one card.");
            return;
        }

        // Creates the human player plus three bots.
        final List<Player> players = createPlayers(inputData);

        // Creates, shuffles a draw pile from a standard deck
        final Deck drawPile = deckFactory.createStandardDeck();
        final int cardsNeeded = players.size() * inputData.getCardsDealt() + 1;
        if (drawPile.size() < cardsNeeded) {
            presenter.prepareFailView("There are not enough cards to start this game.");
            return;
        }
        drawPile.shuffle();

        // deals cards from draw pile
        int numCardsDealt = inputData.getCardsDealt();
        drawPile.dealCards(numCardsDealt, players);

        // Chooses an initial discard card and color.
        final Card firstDiscard = drawPile.drawCard();
        final Game game = gameFactory.create(
                new GameSetting(inputData.getNumBots(), inputData.getCardsDealt()),
                players, drawPile, firstDiscard, initialColor(firstDiscard));

        // Creates and saves the active Game.
        gameDataAccessObject.saveGame(game);

        // Produces an InGameSnapshot and sends it through StartGameOutputBoundary.
        StartGameOutputData startGameOutputData = new StartGameOutputData(
                createSnapshot(game, inputData.getPlayerId()));
        presenter.prepareSuccessView(startGameOutputData);
    }

    private List<Player> createPlayers(StartGameInputData inputData) {
        final List<Player> players = new ArrayList<>();
        final int numBots = inputData.getNumBots();

        players.add(playerFactory.createPlayer(inputData.getPlayerId(), List.of()));
        List<BotPlayer> botPlayers = playerFactory.createBots(numBots);
        players.addAll(botPlayers);

        return players;
    }

    private CardColor initialColor(Card firstDiscard) {
        if (firstDiscard instanceof ColoredCard) {
            return ((ColoredCard) firstDiscard).getColor();
        }
        return CardColor.RED;
    }

    private InGameSnapshot createSnapshot(Game game, String localPlayerId) {
        final Player localPlayer = game.getPlayers().stream()
                .filter(player -> player.getId().equals(localPlayerId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Local player is not in the game."));
        final List<PlayerSnapshot> opponents = new ArrayList<>();
        for (Player player : game.getPlayers()) {
            if (!player.getId().equals(localPlayerId)) {
                opponents.add(new PlayerSnapshot(player.getId(), player.getHand().size(),
                        player.hasDeclaredUno()));
            }
        }
        return new InGameSnapshot(localPlayerId, game.getCurrentPlayer().getId(),
                localPlayer.getHand(), opponents, game.getTopDiscard(), game.getDrawPile().size(),
                game.getDirection(), false, game.isFinished(), game.getWinnerId(), game.getGameId(),
                game.getUnoWindowId(), game.getCurrentColor());
    }
}
