package view;

import interfaceadapter.leaderboard.LeaderboardState;
import interfaceadapter.leaderboard.LeaderboardViewModel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.List;
import java.util.Objects;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * The "Most Wins" leaderboard screen. It only draws the LeaderboardState it is given.
 *
 * <p>The layout is designed at 1280x720 and scaled to fit the window, so it matches
 * the other 1080x610 screens. Images live in src/main/resources/leaderboard/.
 */
public final class LeaderboardView extends JPanel implements PropertyChangeListener {

    private static final int DESIGN_W = 1280;
    private static final int DESIGN_H = 720;

    private static final Color NAVY = new Color(0x0E3460);
    private static final Color MUTED_NAVY = new Color(0x2B4A73);

    private static final String IMAGE_DIR = "/leaderboard/";

    // Layout in design pixels
    private static final int MARGIN = 56;
    private static final int PODIUM_BOTTOM = 642;
    private static final int PANEL_X = 624;
    private static final int PANEL_Y = 128;
    private static final int ROW_X = PANEL_X + 24;
    private static final int ROW_W = 552;
    private static final int ROW_H = 52;
    private static final int YOU_ROW_H = 60;
    private static final int ROW_GAP = 10;
    private static final int FIRST_ROW_Y = 184;
    private static final int MAX_ROWS = 6;
    private static final int RANK_COLUMN = 64;
    private static final int TEXT_INSET = 18;

    private final LeaderboardViewModel viewModel;

    private final BufferedImage background = loadImage("background.png");
    private final BufferedImage avatar = loadImage("avatar.png");
    private final BufferedImage avatarSmall = loadImage("avatar_small.png");
    private final BufferedImage crown = loadImage("crown.png");
    private final BufferedImage sparkles = loadImage("sparkles.png");
    private final BufferedImage trophy = loadImage("trophy.png");
    private final BufferedImage pillLabel = loadImage("pill_label.png");
    private final BufferedImage podiumFirst = loadImage("podium_1st.png");
    private final BufferedImage podiumSecond = loadImage("podium_2nd.png");
    private final BufferedImage podiumThird = loadImage("podium_3rd.png");
    private final BufferedImage listPanel = loadImage("list_panel.png");
    private final BufferedImage row = loadImage("row.png");
    private final BufferedImage rowYou = loadImage("row_you.png");

    private final Font regularFont = loadFont("fonts/Fredoka-Medium.ttf", Font.PLAIN);
    private final Font boldFont = loadFont("fonts/Fredoka-Bold.ttf", Font.BOLD);

    private final ImageButton backButton = new ImageButton(loadImage("back_button.png"), "Back");

    /**
     * Creates the leaderboard screen.
     *
     * @param viewModel the view model holding what to show
     */
    public LeaderboardView(LeaderboardViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);

        setPreferredSize(new Dimension(1080, 610));
        setLayout(null);
        setBackground(new Color(0xFDF5E8));
        add(backButton);
    }

    /**
     * Registers what happens when the back button is pressed.
     *
     * @param listener handles the back navigation request
     */
    public void addBackListener(ActionListener listener) {
        backButton.addActionListener(Objects.requireNonNull(listener));
    }

    @Override
    public void addNotify() {
        super.addNotify();
        viewModel.addPropertyChangeListener(this);
        repaint();
    }

    @Override
    public void removeNotify() {
        viewModel.removePropertyChangeListener(this);
        super.removeNotify();
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        if ("state".equals(event.getPropertyName())) {
            if (SwingUtilities.isEventDispatchThread()) {
                repaint();
            } else {
                SwingUtilities.invokeLater(this::repaint);
            }
        }
    }

    /** Keeps the back button in the right place when the window size changes. */
    @Override
    public void doLayout() {
        final double scale = scale();
        final int size = (int) Math.round(64 * scale);
        backButton.setBounds(
                (int) Math.round(offsetX(scale) + MARGIN * scale),
                (int) Math.round(offsetY(scale) + 36 * scale),
                size, size);
    }

    // ---------------------------------------------------------------- painting

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        final Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);

        // The background fills the whole panel; everything else keeps the design's proportions
        draw(g, background, 0, 0, getWidth(), getHeight());

        final double scale = scale();
        g.translate(offsetX(scale), offsetY(scale));
        g.scale(scale, scale);

        final LeaderboardState state = viewModel.getState();
        paintTitle(g);
        paintPodium(g, state.getPodium());
        paintList(g, state);
        g.dispose();
    }

    private void paintTitle(Graphics2D g) {
        final Font titleFont = bold(60f);
        final Font pillFont = regular(20f);
        final FontMetrics titleFm = g.getFontMetrics(titleFont);

        final String title = "Leaderboard";
        final int titleW = titleFm.stringWidth(title);
        final int groupW = 58 + 16 + titleW + 18 + 150;
        int x = (DESIGN_W - groupW) / 2;
        final int centerY = 68;

        draw(g, trophy, x, centerY - 29, 58, 58);
        x += 58 + 16;

        g.setColor(NAVY);
        g.setFont(titleFont);
        g.drawString(title, x, baseline(titleFm, centerY));
        x += titleW + 18;

        draw(g, pillLabel, x, centerY - 22, 150, 44);
        drawCentered(g, "Most Wins", pillFont, x + 75,
                baseline(g.getFontMetrics(pillFont), centerY), 130);
    }

    private void paintPodium(Graphics2D g, List<LeaderboardState.PodiumSlot> podium) {
        // Shown left to right as 2nd, 1st, 3rd
        paintPodiumColumn(g, slot(podium, 1), "2", podiumSecond, 57, 160, 150, false);
        paintPodiumColumn(g, slot(podium, 0), "1", podiumFirst, 231, 170, 200, true);
        paintPodiumColumn(g, slot(podium, 2), "3", podiumThird, 415, 160, 115, false);
    }

    private void paintPodiumColumn(Graphics2D g, LeaderboardState.PodiumSlot slot, String place,
                                   BufferedImage block, int x, int width, int blockHeight,
                                   boolean winner) {
        final int blockTop = PODIUM_BOTTOM - blockHeight;
        final int centerX = x + width / 2;

        draw(g, block, x, blockTop, width, blockHeight);
        final Font numberFont = bold(winner ? 68f : 54f);
        drawCentered(g, place, numberFont, centerX,
                blockTop + 8 + g.getFontMetrics(numberFont).getAscent(), width);

        final float nameSize = winner ? 28f : 24f;
        final float winsSize = winner ? 20f : 18f;
        final int winsBaseline = blockTop - 14;
        final int nameBaseline = winsBaseline - (int) winsSize - 8;

        if (slot != null) {
            drawCentered(g, slot.getWinsText(), regular(winsSize), centerX, winsBaseline, width);
            drawCentered(g, slot.getName(), bold(nameSize), centerX, nameBaseline, width);
        }

        final int avatarW = winner ? 88 : 72;
        final int avatarH = winner ? 96 : 78;
        final int avatarTop = nameBaseline - (int) nameSize - 4 - avatarH;
        final BufferedImage avatarImage = winner ? avatar : avatarSmall;
        draw(g, avatarImage, centerX - avatarW / 2, avatarTop, avatarW, avatarH);

        if (winner) {
            final int crownTop = avatarTop - 26;
            draw(g, crown, centerX - 28, crownTop, 56, 30);
            draw(g, sparkles, centerX - 60, crownTop - 34, 120, 34);
        }
    }

    private void paintList(Graphics2D g, LeaderboardState state) {
        draw(g, listPanel, PANEL_X, PANEL_Y, 600, 520);

        final Font headerFont = regular(17f);
        g.setFont(headerFont);
        g.setColor(MUTED_NAVY);
        final int headerBaseline = PANEL_Y + 41;
        g.drawString("Rank", ROW_X + TEXT_INSET, headerBaseline);
        g.drawString("Player", ROW_X + TEXT_INSET + RANK_COLUMN, headerBaseline);
        drawRightAligned(g, "Wins", headerFont, ROW_X + ROW_W - TEXT_INSET, headerBaseline);

        final List<LeaderboardState.Row> rows = state.getRows();
        for (int i = 0; i < Math.min(rows.size(), MAX_ROWS); i++) {
            paintRow(g, rows.get(i), FIRST_ROW_Y + i * (ROW_H + ROW_GAP), ROW_H);
        }

        if (state.getYouRow() != null) {
            final int youY = FIRST_ROW_Y + MAX_ROWS * (ROW_H + ROW_GAP) + 6;
            paintRow(g, state.getYouRow(), youY, YOU_ROW_H);
        }

        if (state.getMessage() != null) {
            drawCentered(g, state.getMessage(), regular(22f), PANEL_X + 300,
                    FIRST_ROW_Y + 2 * (ROW_H + ROW_GAP), ROW_W);
        }
    }

    private void paintRow(Graphics2D g, LeaderboardState.Row data, int y, int height) {
        final boolean highlighted = data.isCurrentPlayer();
        draw(g, highlighted ? rowYou : row, ROW_X, y, ROW_W, height);

        final int centerY = y + height / 2;
        final Font rankFont = bold(22f);
        final Font nameFont = highlighted ? bold(23f) : regular(22f);
        final Font winsFont = bold(24f);

        g.setColor(NAVY);
        g.setFont(rankFont);
        g.drawString(data.getRankText(), ROW_X + TEXT_INSET,
                baseline(g.getFontMetrics(rankFont), centerY));

        g.setFont(nameFont);
        final FontMetrics nameFm = g.getFontMetrics(nameFont);
        final int nameMax = ROW_W - TEXT_INSET - RANK_COLUMN - 90;
        g.drawString(fit(data.getName(), nameFm, nameMax),
                ROW_X + TEXT_INSET + RANK_COLUMN, baseline(nameFm, centerY));

        drawRightAligned(g, data.getWinsText(), winsFont, ROW_X + ROW_W - TEXT_INSET,
                baseline(g.getFontMetrics(winsFont), centerY));
    }

    // ---------------------------------------------------------------- helpers

    private double scale() {
        return Math.min((double) getWidth() / DESIGN_W, (double) getHeight() / DESIGN_H);
    }

    private double offsetX(double scale) {
        return (getWidth() - DESIGN_W * scale) / 2;
    }

    private double offsetY(double scale) {
        return (getHeight() - DESIGN_H * scale) / 2;
    }

    private static LeaderboardState.PodiumSlot slot(List<LeaderboardState.PodiumSlot> podium,
                                                    int index) {
        return index < podium.size() ? podium.get(index) : null;
    }

    private static void draw(Graphics2D g, Image image, int x, int y, int w, int h) {
        if (image != null) {
            g.drawImage(image, x, y, w, h, null);
        }
    }

    private static void drawCentered(Graphics2D g, String text, Font font, int centerX,
                                     int baseline, int maxWidth) {
        final FontMetrics fm = g.getFontMetrics(font);
        final String fitted = fit(text, fm, maxWidth);
        g.setFont(font);
        g.setColor(NAVY);
        g.drawString(fitted, centerX - fm.stringWidth(fitted) / 2, baseline);
    }

    private static void drawRightAligned(Graphics2D g, String text, Font font, int rightX,
                                         int baseline) {
        g.setFont(font);
        g.drawString(text, rightX - g.getFontMetrics(font).stringWidth(text), baseline);
    }

    private static int baseline(FontMetrics fm, int centerY) {
        return centerY + (fm.getAscent() - fm.getDescent()) / 2;
    }

    /** Shortens text with "…" so it fits in maxWidth. */
    private static String fit(String text, FontMetrics fm, int maxWidth) {
        if (fm.stringWidth(text) <= maxWidth) {
            return text;
        }
        int end = text.length();
        while (end > 0 && fm.stringWidth(text.substring(0, end) + "…") > maxWidth) {
            end--;
        }
        return text.substring(0, end) + "…";
    }

    private Font regular(float size) {
        return regularFont.deriveFont(size);
    }

    private Font bold(float size) {
        return boldFont.deriveFont(size);
    }

    /** Loads an image from src/main/resources/leaderboard/, or returns null if it's missing. */
    private static BufferedImage loadImage(String fileName) {
        final URL url = LeaderboardView.class.getResource(IMAGE_DIR + fileName);
        if (url == null) {
            System.err.println("Leaderboard image not found: " + IMAGE_DIR + fileName);
            return null;
        }
        try {
            return ImageIO.read(url);
        } catch (IOException e) {
            System.err.println("Could not read leaderboard image: " + e.getMessage());
            return null;
        }
    }

    /**
     * Loads the Fredoka font if it's in resources, otherwise uses the built-in sans-serif font.
     *
     * @param fileName      the font file's path inside the leaderboard resources folder
     * @param fallbackStyle the style of the built-in font to use if the file is missing
     * @return the loaded font, or the built-in fallback
     */
    private static Font loadFont(String fileName, int fallbackStyle) {
        try (InputStream in = LeaderboardView.class.getResourceAsStream(IMAGE_DIR + fileName)) {
            if (in != null) {
                return Font.createFont(Font.TRUETYPE_FONT, in);
            }
        } catch (IOException | FontFormatException e) {
            System.err.println("Could not load font " + fileName + ": " + e.getMessage());
        }
        return new Font(Font.SANS_SERIF, fallbackStyle, 12);
    }

    /** A button drawn entirely by one image, scaled to the button's size. */
    private static final class ImageButton extends JButton {
        private final transient BufferedImage image;

        ImageButton(BufferedImage image, String accessibleName) {
            this.image = image;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(accessibleName);
            getAccessibleContext().setAccessibleName(accessibleName);
            if (image == null) {
                setText("<");
            }
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            if (image == null) {
                super.paintComponent(graphics);
                return;
            }
            final Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.drawImage(image, 0, 0, getWidth(), getHeight(), null);
            if (getModel().isPressed()) {
                g.setColor(new Color(0, 0, 0, 40));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), getWidth() / 2, getHeight() / 2);
            }
            g.dispose();
        }
    }
}