package view;

import entity.BotPlayer;
import entity.Deck;
import entity.Game;
import entity.Player;
import entity.card.Card;
import entity.card.CardColor;
import entity.card.DrawTwoCard;
import entity.card.NumberCard;
import entity.card.ReverseCard;
import entity.card.SkipCard;
import entity.card.WildCard;
import entity.card.WildDrawFourCard;
import entity.gameSetting;
import interface_adapter.declareuno.DeclareUnoController;
import interface_adapter.drawcard.DrawCardController;
import interface_adapter.ingame.InGameStateMapper;
import interface_adapter.ingame.InGameViewModel;
import use_case.ingame.InGameSnapshot;
import use_case.ingame.PlayerSnapshot;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * IntelliJ-runnable visual preview of the production {@link InGameView}.
 *
 * <p>This class intentionally belongs to test sources: it supplies representative data for
 * design inspection without participating in the application's normal startup path.</p>
 */
public final class InGameViewPreview {
    private InGameViewPreview() {
    }

    /** Launches the preview on the Swing event dispatch thread. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(InGameViewPreview::showPreview);
    }

    private static void showPreview() {
        final Game game = createSampleGame();
        final InGameViewModel viewModel = new InGameViewModel();
        final InGameSnapshot snapshot = createSnapshot(game);

        viewModel.setState(new InGameStateMapper().map(snapshot,
                "Your turn — play a yellow card or draw."));

        final InGameView inGameView = new InGameView(viewModel);
        // These existing no-op controllers make the visible preview controls safe to click.
        inGameView.setDrawCardController(new DrawCardController());
        inGameView.setDeclareUnoController(new DeclareUnoController());

        final JFrame frame = new JFrame("UNO — InGameView Preview");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.add(inGameView, BorderLayout.CENTER);
        frame.pack();
        frame.setLocationByPlatform(true);
        frame.setVisible(true);

        viewModel.notifyStateChanged();
    }

    private static Game createSampleGame() {
        final Player alex = new Player("Alex", List.of(
                new NumberCard(CardColor.YELLOW, 7),
                new NumberCard(CardColor.RED, 3),
                new NumberCard(CardColor.BLUE, 9),
                new SkipCard(CardColor.YELLOW),
                new DrawTwoCard(CardColor.GREEN),
                new ReverseCard(CardColor.RED),
                new WildCard(),
                new WildDrawFourCard()));
        final BotPlayer mayaBot = new BotPlayer("Maya", List.of(new NumberCard(CardColor.GREEN, 1)));
        mayaBot.declareUno();
        final BotPlayer noahBot = new BotPlayer("Noah", List.of(
                new NumberCard(CardColor.BLUE, 2), new SkipCard(CardColor.RED),
                new NumberCard(CardColor.YELLOW, 5), new WildCard()));
        final BotPlayer priyaBot = new BotPlayer("Priya", List.of(
                new NumberCard(CardColor.RED, 0), new DrawTwoCard(CardColor.YELLOW),
                new NumberCard(CardColor.GREEN, 8), new ReverseCard(CardColor.BLUE),
                new NumberCard(CardColor.RED, 6), new WildDrawFourCard()));

        final Deck drawPile = new Deck();
        for (int number = 0; number < 39; number++) {
            drawPile.addCard(new NumberCard(CardColor.values()[number % CardColor.values().length],
                    number % 10));
        }

        return new Game(new gameSetting(3, 7), List.of(alex, mayaBot, noahBot, priyaBot),
                drawPile, new NumberCard(CardColor.YELLOW, 2), CardColor.YELLOW);
    }

    private static InGameSnapshot createSnapshot(Game game) {
        final Player localPlayer = game.getCurrentPlayer();
        final List<PlayerSnapshot> opponents = new ArrayList<>();
        for (Player player : game.getPlayers()) {
            if (player != localPlayer) {
                opponents.add(new PlayerSnapshot(player.getId(), player.getHand().size(),
                        player.hasDeclaredUno()));
            }
        }

        final List<Card> localHand = localPlayer.getHand();
        return new InGameSnapshot(localPlayer.getId(), localPlayer.getId(), localHand, opponents,
                game.getTopDiscard(), game.getDrawPile().size(), game.getDirection(),
                localHand.size() <= 2, game.isFinished(), game.getWinnerId());
    }
}
