package view;

import java.awt.Component;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Window;
import java.awt.GridLayout;
import java.net.URL;
import java.text.ParseException;
import java.util.Objects;

import javax.swing.*;

/**
 * Displays game setup options for a game with three bots.
 */
public final class GameSetupView {

    private static final Color NAVY = new Color(0, 35, 70);
    private static final Color BLUE = new Color(185, 222, 249);
    private static final Color YELLOW = new Color(255, 235, 185);

    private GameSetupView() {
    }

    /**
     * Displays the game setup dialog.
     *
     * @param parent the component used to position the dialog
     * @return the selected hand size, or null if the user cancels
     */
    public static Integer showDialog(Component parent) {

        Window owner;

        if (parent == null) {
            owner = null;
        }
        else {
            owner = SwingUtilities.getWindowAncestor(parent);
        }

        JDialog dialog = new JDialog(
                owner,
                "Game Setup",
                Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);

        Integer[] selectedCards = new Integer[1];

        BackgroundPanel background =
                new BackgroundPanel("/backgrounds/Setting_view.png");
        background.setPreferredSize(new Dimension(900, 506));
        background.setLayout(null);

        //Title
        JLabel title = createLabel("Game Setup", 42);
        title.setBounds(220, 82, 460, 55);
        background.add(title);

        JLabel subtitle = createLabel("Get ready to play!", 23);
        subtitle.setBounds(220, 140, 460, 35);
        background.add(subtitle);

        //Number of bots
        JLabel botsText = createLabel("Number of bots:", 23);
        botsText.setHorizontalAlignment(SwingConstants.LEFT);
        botsText.setBounds(210, 210, 320, 48);
        background.add(botsText);

        JLabel botsValue = createLabel("3", 30);
        botsValue.setOpaque(true);
        botsValue.setBackground(BLUE);
        botsValue.setBorder(
                BorderFactory.createLineBorder(NAVY, 2, true)
        );
        botsValue.setBounds(540, 210, 140, 48);
        background.add(botsValue);

        //Hand Size
        JLabel cardsText = createLabel(
                "Initial cards per player:", 23
        );
        cardsText.setHorizontalAlignment(SwingConstants.LEFT);
        cardsText.setBounds(210, 277, 320, 48);
        background.add(cardsText);

        JSpinner cardsSpinner = createCardsSpinner();
        cardsSpinner.setBounds(540, 277, 140, 48);
        background.add(cardsSpinner);

        //Cancel
        JButton cancelButton = createButton("Cancel", YELLOW);
        cancelButton.setBounds(215, 355, 210, 55);
        cancelButton.addActionListener(event -> dialog.dispose());
        background.add(cancelButton);

        //Start
        JButton startButton = createButton("Start Game", BLUE);
        startButton.setBounds(455, 355, 230, 55);

        startButton.addActionListener(event -> {
            try {
                cardsSpinner.commitEdit();
                selectedCards[0] =
                        ((Number) cardsSpinner.getValue()).intValue();

                dialog.dispose();
            }
            catch (ParseException exception) {
                JOptionPane.showMessageDialog(
                        dialog,
                        "please enter a whole number between 4 and 15.",
                        "Invalid hand size",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
        background.add(startButton);

        dialog.setContentPane(background);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        return selectedCards[0];
    }

    private static JSpinner createCardsSpinner() {
        JSpinner spinner = new JSpinner(
                new SpinnerNumberModel(7, 4, 15, 1)
        );

        spinner.setFont(
                new Font(Font.SANS_SERIF, Font.BOLD, 28)
        );
        spinner.setBorder(
                BorderFactory.createLineBorder(NAVY, 2, true)
        );

        spinner.setFont(
                new Font(Font.SANS_SERIF, Font.BOLD, 28)
        );
        spinner.setBorder(
                BorderFactory.createLineBorder(NAVY, 2, true)
        );

        JSpinner.NumberEditor editor =
                (JSpinner.NumberEditor) spinner.getEditor();

        JFormattedTextField textField = editor.getTextField();
        textField.setHorizontalAlignment(SwingConstants.CENTER);
        textField.setForeground(NAVY);
        textField.setBackground(BLUE);
        textField.setFocusLostBehavior(JFormattedTextField.PERSIST);

        return spinner;
    }

    private static JLabel createLabel(String text, int fontSize) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);

        label.setFont(
                new Font(Font.SANS_SERIF, Font.BOLD, fontSize)
        );
        label.setForeground(NAVY);

        return label;
    }

    private static JButton createButton(String text, Color color) {
        JButton button = new JButton(text);

        button.setFont(
                new Font(Font.SANS_SERIF, Font.BOLD, 26)
        );
        button.setForeground(NAVY);
        button.setBackground(color);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBorder(
                BorderFactory.createLineBorder(NAVY, 3, true));
        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static final class BackgroundPanel extends JPanel {

        private final Image backgroundImage;

        private BackgroundPanel() {
            URL imageUrl = GameSetupView.class.getResource(
                    "/backgrounds/Game_setup.png"
            );

            backgroundImage = new ImageIcon(
                    Objects.requireNonNull(
                            imageUrl,
                            "Missing background: /backgrounds/Game_setup.png"
                    )
            ).getImage();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            graphics.drawImage(
                    backgroundImage,
                    0,
                    0,
                    getWidth(),
                    getHeight(),
                    this
            );
        }
    }
}
