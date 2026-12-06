package view;

import entity.card.Card;
import entity.card.CardColor;
import entity.card.CardType;
import interface_adapter.botturns.BotTurnsController;
import interface_adapter.declareuno.DeclareUnoController;
import interface_adapter.drawcard.DrawCardController;
import interface_adapter.ingame.CardImageProvider;
import interface_adapter.ingame.InGameState;
import interface_adapter.ingame.InGameViewModel;
import interface_adapter.ingame.InGameViewModelListener;
import interface_adapter.ingame.PlayerViewModel;
import interface_adapter.playcard.PlayCardController;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;


/**
 * The screen with a card table where the local player plays UNO.
 *
 * <p>The panel only renders {@link InGameState} and delegates user actions to controllers.
 * Gameplay state is prepared by use-case presenters and published through the view model.</p>
 */
public class InGameView extends JPanel implements InGameViewModelListener {
    private static final int DESIGN_WIDTH = 1080;
    private static final int DESIGN_HEIGHT = 610;
    private static final int BOT_TURN_DELAY_MS = 3000;
    private static final int CARD_WIDTH = 60;
    private static final int CARD_HEIGHT = 88;
    private static final int AVATAR_WIDTH = 46;
    private static final int AVATAR_HEIGHT = 44;
    private static final int MAX_VISIBLE_PILE_CARDS = 3;
    private static final Rectangle DRAW_PILE_BOUNDS =
            new Rectangle(355, 240, 100, 110);


    private final InGameViewModel inGameViewModel;
    private final CardImageProvider imageProvider = new CardImageProvider();
    private final JButton declareUnoButton = new JButton();
    private final BufferedImage tableBackground =
            loadRequiredImage("/backgrounds/inGame_background.png");
    private final BufferedImage playerAvatar =
            loadRequiredImage("/player_avatar.png");
    private final BufferedImage cardBack =
            loadRequiredImage("/cards/card_back.png");

    private DrawCardController drawCardController;
    private PlayCardController playCardController;
    private DeclareUnoController declareUnoController;

    private javax.swing.Timer unoTimer;
    private String timedGameId;
    private String timedUnoWindowId;
    private BotTurnsController botTurnsController;
    private Timer botTurnTimer;

    /**
     * Creates the in-game table panel and connects it to its view model.
     *
     * @param inGameViewModel the source of display state for this panel
     */
    public InGameView(InGameViewModel inGameViewModel) {
        if (inGameViewModel == null) {
            throw new NullPointerException("inGameViewModel");
        }
        this.inGameViewModel = inGameViewModel;
        this.inGameViewModel.addListener(this);

        setLayout(null);
        setOpaque(true);
        setPreferredSize(new Dimension(DESIGN_WIDTH, DESIGN_HEIGHT));
        setBackground(new Color(246, 241, 229));

        final ImageIcon unoIcon = new ImageIcon(
                java.util.Objects.requireNonNull(
                        getClass().getResource("/icons/Declare UNO.jpg")));

        final Image scaledImage = unoIcon.getImage()
                .getScaledInstance(140, 76, Image.SCALE_SMOOTH);

        declareUnoButton.setIcon(new ImageIcon(scaledImage));
        declareUnoButton.setBorderPainted(false);
        declareUnoButton.setContentAreaFilled(false);
        declareUnoButton.setFocusPainted(false);
        declareUnoButton.setFocusable(false);
        declareUnoButton.setToolTipText("Declare UNO");
        declareUnoButton.getAccessibleContext()
                .setAccessibleName("Declare UNO");
        declareUnoButton.addActionListener(event -> {
            if (!inGameViewModel.getState().isGameFinished() && declareUnoController != null) {
                declareUnoController.execute(inGameViewModel.getState().getLocalPlayerId());
            }
        });
        add(declareUnoButton);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                handleBoardClick(event);
            }
        });
        stateChanged();
    }

    /** Refreshes the table from the view model on the Swing event dispatch thread.
     * Positions child components according to the scaled board coordinates.
     */
    @Override
    public void stateChanged() {
        if (SwingUtilities.isEventDispatchThread()) {
            refreshFromState();
        } else {
            SwingUtilities.invokeLater(this::refreshFromState);
        }
    }

    /**
     * Paints the complete game board using the current view-model state.
     *
     */
    @Override
    public void doLayout() {
        declareUnoButton.setBounds(boardX(43),
                boardY(496),
                boardLength(140),
                boardLength(76));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        final Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.translate(boardOffsetX(), boardOffsetY());
        g.scale(scale(), scale());

        final InGameState state = inGameViewModel.getState();
        g.drawImage(tableBackground, 0, 0, DESIGN_WIDTH, DESIGN_HEIGHT, null);
        drawOpponents(g, state.getOtherPlayers());
        drawPiles(g, state);
        drawStatus(g, state);
        drawCurrentPlayerHand(g, state.getCurrentPlayerHand());
        drawCurrentPlayer(g, state.getLocalPlayerId());
        if (state.isGameFinished()) {
            drawFinishedOverlay(g, state.getWinnerId());
        }
        g.dispose();
    }

    /**
     * Synchronizes Swing components with the current state and requests a redraw.
     */
    private void refreshFromState() {
        final InGameState state = inGameViewModel.getState();
        declareUnoButton.setVisible(state.isDeclareUnoVisible());
        declareUnoButton.setEnabled(state.isDeclareUnoVisible()
                && !state.isGameFinished() && declareUnoController != null);
        revalidate();
        repaint();
        updateUnoTimer(state);
        updateBotTimer(state);
    }

    /**
     * Draws the visible opponents in their fixed positions around the table.
     *
     * @param g the graphics context for the board
     * @param opponents the opponents to render
     */
    private void drawOpponents(Graphics2D g, List<PlayerViewModel> opponents) {
        if (opponents.size() > 0) {
            drawOpponent(g, opponents.get(1),
                    517, 3, 540, 63, 0);
        }
        if (opponents.size() > 1) {
            drawOpponent(g, opponents.get(0),
                    16, 279, 39, 340, -90);
        }
        if (opponents.size() > 2) {
            drawOpponent(g, opponents.get(2),
                    1018, 279, 1041, 340, 90);
        }
    }

    /**
     * Draws one opponent's avatar, name, and face-down hand.
     *
     * @param g the graphics context for the board
     * @param opponent the opponent display data
     * @param avatarX the avatar's horizontal design coordinate
     * @param avatarY the avatar's vertical design coordinate
     * @param titleX the name's horizontal design coordinate
     * @param titleY the name's vertical design coordinate
     * @param handDegrees the rotation to apply to the opponent's hand
     */
    private void drawOpponent(Graphics2D g, PlayerViewModel opponent,
                              int avatarX, int avatarY,
                              int titleX, int titleY, int handDegrees) {
        drawAvatar(g, avatarX, avatarY);
        final String displayName = opponent.isUnoDeclared()
                ? opponent.getPlayerId() + " (UNO!)" : opponent.getPlayerId();
        drawTitle(g, displayName, titleX, titleY);
        if (handDegrees == 0) {
            drawTopHand(g, opponent.getHandSize());
        } else if (handDegrees < 0) {
            drawSideHand(g, 79, 213, handDegrees, opponent.getHandSize());
        } else {
            drawSideHand(g, 935, 213, handDegrees, opponent.getHandSize());
        }
    }

    /**
     * Draws the draw pile, discard pile, and their captions.
     *
     * @param g the graphics context for the board
     * @param state the game state that supplies pile contents
     */
    private void drawPiles(Graphics2D g, InGameState state) {
        drawBackPile(g, 373, 252, state.getDrawPileCount());
        drawCaption(g, "DRAW", 409, 370);
        drawDiscardPile(g, 585, 252, state.getTopDiscardCard());
        drawCaption(g, "DISCARD", 609, 370);
        if (state.getCurrentColor() != null) {
            drawCaption(g,
                    "Current colour: " + state.getCurrentColor().name(),
                    DESIGN_WIDTH / 2, 393);
        }
    }

    /**
     * Draws a horizontal face-down hand at the top of the board.
     *
     * @param g the graphics context for the board
     * @param cardCount the number of cards to draw
     */
    private void drawTopHand(Graphics2D g, int cardCount) {
        if (cardCount <= 0) {
            return;
        }
        final int spacing = compressedSpacing(cardCount,
                46, 500, CARD_WIDTH);
        final int handWidth = CARD_WIDTH + spacing * (cardCount - 1);
        final int startX = (DESIGN_WIDTH - handWidth) / 2;
        for (int index = 0; index < cardCount; index++) {
            drawCard(g, cardBack, startX + index * spacing, 75, 0);
        }
    }

    /**
     * Draws a vertical, rotated face-down hand at a side of the board.
     *
     * @param g the graphics context for the board
     * @param x the hand's horizontal design coordinate
     * @param y the hand's vertical design coordinate
     * @param degrees the rotation to apply to each card
     * @param cardCount the number of cards to draw
     */
    private void drawSideHand(Graphics2D g, int x, int y,
                              int degrees, int cardCount) {
        if (cardCount <= 0) {
            return;
        }
        final int spacing = compressedSpacing(cardCount,
                35, 250, CARD_WIDTH);
        for (int index = 0; index < cardCount; index++) {
            drawCard(g, cardBack, x, y + index * spacing, degrees);
        }
    }

    // TODO: does drawBackpile render all number of cards?
    /**
     * Draws up to the configured maximum number of face-down draw-pile cards.
     *
     * @param g the graphics context for the board
     * @param x the pile's horizontal design coordinate
     * @param y the pile's vertical design coordinate
     * @param cardCount the total number of cards in the pile
     */
    private void drawBackPile(Graphics2D g, int x, int y, int cardCount) {
        final int visibleCardCount = Math.min(Math.max(0, cardCount), MAX_VISIBLE_PILE_CARDS);
        for (int index = visibleCardCount - 1; index >= 0; index--) {
            drawCard(g, cardBack, x - index * 5, y - index * 4, -4);
        }
    }

    /**
     * Draws the top card of the discard pile when one is available.
     *
     * @param g the graphics context for the board
     * @param x the pile's horizontal design coordinate
     * @param y the pile's vertical design coordinate
     * @param card the top discard card, or {@code null} for an empty pile
     */
    private void drawDiscardPile(Graphics2D g, int x, int y, Card card) {
        if (card != null) {
            drawCard(g, imageProvider.getImage(card), x, y, -4);
        }
    }

    /**
     * Draws the local player's face-up hand along the bottom of the board.
     *
     * @param g the graphics context for the board
     * @param hand the cards held by the local player
     */
    private void drawCurrentPlayerHand(Graphics2D g, List<Card> hand) {
        final int cardCount = hand.size();
        if (cardCount == 0) {
            return;
        }
        final int spacing = compressedSpacing(cardCount,
                64, 720, CARD_WIDTH);
        final int handWidth = CARD_WIDTH + spacing * (cardCount - 1);
        final int startX = (DESIGN_WIDTH - handWidth) / 2;
        for (int index = 0; index < cardCount; index++) {
            drawCard(g, imageProvider.getImage(hand.get(index)), startX + index * spacing,
                    486, 0);
        }
    }

    /**
     * Draws the local player's avatar and display name.
     *
     * @param g the graphics context for the board
     * @param localPlayerId the local player's identifier
     */
    private void drawCurrentPlayer(Graphics2D g, String localPlayerId) {
        drawAvatar(g, 927, 496);
        drawTitle(g, localPlayerId.isBlank() ? "YOU" : localPlayerId, 950, 565);
    }

    /**
     * Draws the status message or a default turn indicator.
     *
     * @param g the graphics context for the board
     * @param state the game state that supplies status information
     */
    private void drawStatus(Graphics2D g, InGameState state) {
        String message = state.getStatusMessage();
        if (message == null || message.isBlank()) {
            message = canLocalPlayerAct() ? "Your turn" : "Waiting for "
                    + state.getActivePlayerId();
        }
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        g.setColor(new Color(20, 59, 106));
        final int width = g.getFontMetrics().stringWidth(message);
        g.drawString(message, (DESIGN_WIDTH - width) / 2, 414);
    }

    /**
     * Draws an overlay announcing that the game has ended and identifying its winner.
     *
     * @param g the graphics context for the board
     * @param winnerId the winner's identifier, if available
     */
    private void drawFinishedOverlay(Graphics2D g, String winnerId) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(330, 205, 420, 120, 22, 22);
        final String message = (winnerId == null || winnerId.isBlank())
                ? "Game finished" : winnerId + " wins!";
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
        final int width = g.getFontMetrics().stringWidth(message);
        g.drawString(message, (DESIGN_WIDTH - width) / 2, 275);
    }

    /**
     * Draws one card image at a design position with an optional rotation.
     *
     * @param g the graphics context for the board
     * @param cardImage the image to draw
     * @param x the card's horizontal design coordinate
     * @param y the card's vertical design coordinate
     * @param degrees the clockwise rotation angle in degrees
     */
    private void drawCard(Graphics2D g, Image cardImage, int x, int y, int degrees) {
        final Graphics2D card = (Graphics2D) g.create();
        card.translate(x + CARD_WIDTH / 2.0, y + CARD_HEIGHT / 2.0);
        card.rotate(Math.toRadians(degrees));
        card.translate(-CARD_WIDTH / 2.0, -CARD_HEIGHT / 2.0);
        card.drawImage(cardImage, 0, 0, CARD_WIDTH, CARD_HEIGHT, null);
        card.dispose();
    }

    /**
     * Draws the standard player avatar at a design position.
     *
     * @param g the graphics context for the board
     * @param x the avatar's horizontal design coordinate
     * @param y the avatar's vertical design coordinate
     */
    private void drawAvatar(Graphics2D g, int x, int y) {
        g.drawImage(playerAvatar, x, y, AVATAR_WIDTH, AVATAR_HEIGHT, null);
    }

    /**
     * Draws centered black player-name text at a design position.
     *
     * @param g the graphics context for the board
     * @param text the text to draw
     * @param x the horizontal center coordinate
     * @param y the baseline's vertical coordinate
     */
    private void drawTitle(Graphics2D g, String text, int x, int y) {
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        final int width = g.getFontMetrics().stringWidth(text);
        g.setColor(Color.BLACK);
        g.drawString(text, x - width / 2, y);
    }

    /**
     * Draws a centered blue caption at a design position.
     *
     * @param g the graphics context for the board
     * @param text the caption text
     * @param x the horizontal center coordinate
     * @param y the baseline's vertical coordinate
     */
    private void drawCaption(Graphics2D g, String text, int x, int y) {
        g.setColor(new Color(20, 59, 106));
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        final int width = g.getFontMetrics().stringWidth(text);
        g.drawString(text, x - width / 2, y);
    }

    /**
     * Interprets a board click as either drawing a card or playing a hand card.
     *
     * @param event the mouse-click event to process
     */
    private void handleBoardClick(MouseEvent event) {
        if (!canLocalPlayerAct() || scale() <= 0.0) {
            return;
        }
        final int designX = (int) ((event.getX() - boardOffsetX()) / scale());
        final int designY = (int) ((event.getY() - boardOffsetY()) / scale());
        if (DRAW_PILE_BOUNDS.contains(designX, designY) && drawCardController != null) {
            drawCardController.execute(inGameViewModel.getState().getLocalPlayerId());
            return;
        }

        final int cardIndex = handCardAt(designX, designY);
        if (cardIndex >= 0 && playCardController != null) {
            playSelectedCard(cardIndex);
        }
    }

    /**
     * Finds the local hand card occupying a design coordinate.
     *
     * @param designX the horizontal board coordinate
     * @param designY the vertical board coordinate
     * @return the selected card index, or {@code -1} when no card contains the coordinate
     */
    private int handCardAt(int designX, int designY) {
        final List<Card> hand = inGameViewModel.getState().getCurrentPlayerHand();
        final int cardCount = hand.size();
        if (cardCount == 0) {
            return -1;
        }
        final int spacing = compressedSpacing(cardCount,
                64, 720, CARD_WIDTH);
        final int handWidth = CARD_WIDTH + spacing * (cardCount - 1);
        final int startX = (DESIGN_WIDTH - handWidth) / 2;
        for (int index = cardCount - 1; index >= 0; index--) {
            if (new Rectangle(startX + index * spacing, 486, CARD_WIDTH, CARD_HEIGHT)
                    .contains(designX, designY)) {
                return index;
            }
        }
        return -1;
    }

    /**
     * Requests that the selected hand card be played, prompting for wild-card colour if needed.
     *
     * @param cardIndex the index of the selected local hand card
     */
    private void playSelectedCard(int cardIndex) {
        final InGameState state = inGameViewModel.getState();
        final Card card = state.getCurrentPlayerHand().get(cardIndex);
        CardColor chosenColor = null;
        if (card.getCardType() == CardType.WILD || card.getCardType() == CardType.WILD_DRAW_FOUR) {
            chosenColor = (CardColor) JOptionPane.showInputDialog(this,
                    "Choose a colour", "Wild card",
                    JOptionPane.PLAIN_MESSAGE, null, CardColor.values(), CardColor.RED);
            if (chosenColor == null) {
                return;
            }
        }
        playCardController.execute(state.getLocalPlayerId(), cardIndex, chosenColor);
    }

    /**
     * Determines whether the local player may currently perform a game action.
     *
     * @return {@code true} when the game is active and it is the local player's turn
     */
    private boolean canLocalPlayerAct() {
        final InGameState state = inGameViewModel.getState();
        return !state.isGameFinished() && !state.getLocalPlayerId().isBlank()
                && state.getLocalPlayerId().equals(state.getActivePlayerId());
    }

    /**
     * Loads a required image resource and reports a clear failure when it is unavailable.
     *
     * @param resourcePath the classpath location of the image
     * @return the decoded image
     * @throws IllegalStateException if the resource is missing or cannot be read
     */
    private static BufferedImage loadRequiredImage(String resourcePath) {
        try (InputStream stream = InGameView.class.getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new IllegalStateException("Required UI image is missing: " + resourcePath);
            }
            final BufferedImage image = ImageIO.read(stream);
            if (image == null) {
                throw new IllegalStateException("Required UI image could not be read: "
                        + resourcePath);
            }
            return image;
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load UI image: " + resourcePath, exception);
        }
    }

    /**
     * Calculates card spacing that fits a hand within its allowed span.
     *
     * @param cardCount the number of cards in the hand
     * @param preferredSpacing the normal gap between adjacent cards
     * @param maximumSpan the maximum horizontal or vertical space available
     * @param cardWidth the width of one card along the layout axis
     * @return a spacing value no smaller than ten pixels
     */
    private static int compressedSpacing(int cardCount, int preferredSpacing,
                                         int maximumSpan,
                                         int cardWidth) {
        if (cardCount < 2) {
            return preferredSpacing;
        }
        return Math.max(10, Math.min(preferredSpacing,
                (maximumSpan - cardWidth) / (cardCount - 1)));
    }

    /**
     * Calculates the scale that fits the fixed design board within this panel.
     *
     * @return the uniform board scale factor
     */
    private double scale() {
        return Math.min((double) getWidth() / DESIGN_WIDTH, (double) getHeight() / DESIGN_HEIGHT);
    }

    /**
     * Calculates the horizontal offset used to center the scaled board.
     *
     * @return the board's left offset in panel pixels
     */
    private int boardOffsetX() {
        return (getWidth()
                - (int) Math.round(DESIGN_WIDTH * scale())) / 2;
    }

    /**
     * Calculates the vertical offset used to center the scaled board.
     *
     * @return the board's top offset in panel pixels
     */
    private int boardOffsetY() {
        return (getHeight()
                - (int) Math.round(DESIGN_HEIGHT * scale())) / 2;
    }

    /**
     * Converts a horizontal design coordinate to a panel coordinate.
     *
     * @param designX the horizontal coordinate in the fixed board design
     * @return the corresponding horizontal panel coordinate
     */
    private int boardX(int designX) {
        return boardOffsetX() + boardLength(designX);
    }

    /**
     * Converts a vertical design coordinate to a panel coordinate.
     *
     * @param designY the vertical coordinate in the fixed board design
     * @return the corresponding vertical panel coordinate
     */
    private int boardY(int designY) {
        return boardOffsetY() + boardLength(designY);
    }

    /**
     * Converts a length from design units to scaled panel pixels.
     *
     * @param designLength the length in fixed board-design units
     * @return the scaled length in panel pixels
     */
    private int boardLength(int designLength) {
        return (int) Math.round(designLength * scale());
    }

    // -------- Controller setters ----------

    /**
     * Sets the controller used when the local player clicks the draw pile.
     *
     * @param drawCardController the draw-card controller
     */
    public void setDrawCardController(DrawCardController drawCardController) {
        this.drawCardController = drawCardController;
        stateChanged();
    }

    /**
     * Sets the controller used when the local player selects a hand card.
     *
     * @param playCardController the play-card controller
     */
    public void setPlayCardController(PlayCardController playCardController) {
        this.playCardController = playCardController;
    }

    /**
     * Sets the controller used when the local player declares UNO.
     *
     * @param declareUnoController the declare-UNO controller
     */
    public void setDeclareUnoController(DeclareUnoController declareUnoController) {
        this.declareUnoController = declareUnoController;
        stateChanged();
    }

    /**
     * Starts one timer for each UNO declaration window.
     */
    private void updateUnoTimer(InGameState state) {
        final String gameId = state.getGameId();
        final String windowId = state.getUnoWindowId();

        if (!state.isDeclareUnoVisible()
                || state.isGameFinished()
                || gameId == null
                || windowId == null
                || declareUnoController == null) {
            stopUnoTimer();
            return;
        }

        // Refreshing the same window must not restart its five seconds.
        if (gameId.equals(timedGameId)
                && windowId.equals(timedUnoWindowId)) {
            return;
        }

        stopUnoTimer();

        timedGameId = gameId;
        timedUnoWindowId = windowId;
        final String playerId = state.getLocalPlayerId();

        unoTimer = new javax.swing.Timer(5000, event -> {
            if (gameId.equals(timedGameId)
                    && windowId.equals(timedUnoWindowId)
                    && declareUnoController != null) {
                declareUnoController.handleTimeout(
                        gameId, windowId, playerId);
            }
        });

        unoTimer.setRepeats(false);
        unoTimer.start();
    }

    /**
     * Stops the timer and clears its window identifiers.
     */
    private void stopUnoTimer() {
        if (unoTimer != null) {
            unoTimer.stop();
            unoTimer = null;
        }

        timedGameId = null;
        timedUnoWindowId = null;
    }

    /**
     * Sets the bot turns controller and refreshes the view.
     *
     * @param botTurnsController the controller that handles bot turn requests
     */
    public void setBotTurnsController(
            BotTurnsController botTurnsController) {
        this.botTurnsController = botTurnsController;
        stateChanged();
    }

    private void stopBotTimer() {
        if (botTurnTimer != null) {
            botTurnTimer.stop();
            botTurnTimer = null;
        }
    }

    private void updateBotTimer(InGameState state) {
        stopBotTimer();

        if (botTurnsController == null
                || state.isGameFinished()
                || state.getGameId() == null
                || state.getLocalPlayerId().isBlank()
                || state.getActivePlayerId().isBlank()
                || state.getLocalPlayerId().equals(state.getActivePlayerId())
                || state.getUnoWindowId() != null
                || state.isDeclareUnoVisible()) {
            return;
        }

        final String gameId = state.getGameId();
        final String localPlayerId = state.getLocalPlayerId();
        final String botId = state.getActivePlayerId();

        botTurnTimer = new Timer(BOT_TURN_DELAY_MS, event -> {
            stopBotTimer();

            final InGameState current = inGameViewModel.getState();

            if (!isShowing()
                    || current.isGameFinished()
                    || current.getUnoWindowId() != null
                    || current.isDeclareUnoVisible()
                    || !gameId.equals(current.getGameId())
                    || !localPlayerId.equals(current.getLocalPlayerId())
                    || !botId.equals(current.getActivePlayerId())) {
                return;
            }

            botTurnsController.execute(gameId, localPlayerId, botId);
        });

        botTurnTimer.setRepeats(false);
        botTurnTimer.start();
    }
}
