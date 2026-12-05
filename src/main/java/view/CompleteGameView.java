package view;

import interface_adapter.completegame.CompleteGameController;
import interface_adapter.completegame.CompleteGameState;
import interface_adapter.completegame.CompleteGameViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Displays the saved game result or an error with a retry action.
 */
public final class CompleteGameView extends BackgroundPanel
        implements PropertyChangeListener {

    private final CompleteGameViewModel viewModel;
    private final JLabel resultLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel winnerLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel statusLabel = new JLabel("", SwingConstants.CENTER);
    private final JTextArea errorArea = new JTextArea(2, 30);
    private final RoundedButton retryButton =
            new RoundedButton("Retry Save", 160, 44);
    private final RoundedButton backButton =
            new RoundedButton("Back to Lobby", 180, 44);

    /**
     * Creates the completion screen and connects its retry action.
     *
     * @param viewModel  supplies the completion display state
     * @param controller handles requests to retry game completion
     * @throws NullPointerException if either argument is null
     */
    public CompleteGameView(CompleteGameViewModel viewModel,
                            CompleteGameController controller) {
        this.viewModel = Objects.requireNonNull(viewModel);
        Objects.requireNonNull(controller);

        setPreferredSize(new Dimension(1080, 610));
        setLayout(new GridBagLayout());

        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(new Color(250, 247, 244));
        content.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        content.setPreferredSize(new Dimension(520, 330));

        resultLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
        winnerLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 20));
        content.add(resultLabel, BorderLayout.NORTH);

        errorArea.setEditable(false);
        errorArea.setOpaque(false);
        errorArea.setLineWrap(true);
        errorArea.setWrapStyleWord(true);
        errorArea.setForeground(new Color(170, 30, 30));
        errorArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));

        JPanel details = new JPanel(new GridLayout(3, 1, 0, 10));
        details.setOpaque(false);
        details.add(winnerLabel);
        details.add(statusLabel);
        details.add(errorArea);
        content.add(details, BorderLayout.CENTER);

        retryButton.addActionListener(event -> controller.execute());
        backButton.setEnabled(false);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttons.setOpaque(false);
        buttons.add(retryButton);
        buttons.add(backButton);
        content.add(buttons, BorderLayout.SOUTH);

        add(content);
        updateView();
    }

    /**
     * Registers navigation supplied by the application builder.
     */
    public void addBackListener(ActionListener listener) {
        Objects.requireNonNull(listener);
        backButton.addActionListener(event -> {
            boolean saved = viewModel.getState().isResultSaved();
            if (saved || JOptionPane.showConfirmDialog(this,
                    "The result has not been saved. Return to the lobby anyway?",
                    "Return to lobby", JOptionPane.YES_NO_OPTION)
                    == JOptionPane.YES_OPTION) {
                listener.actionPerformed(event);
            }
        });
        backButton.setEnabled(true);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        viewModel.addPropertyChangeListener(this);
        updateView();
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
                updateView();
            } else {
                SwingUtilities.invokeLater(this::updateView);
            }
        }
    }

    private void updateView() {
        CompleteGameState state = viewModel.getState();
        resultLabel.setText(state.getResultText());
        winnerLabel.setText(state.getWinnerText());
        statusLabel.setText(state.isResultSaved()
                ? "Statistics saved." : "Statistics not saved.");
        statusLabel.setForeground(state.isResultSaved()
                ? new Color(35, 120, 65) : new Color(150, 90, 20));
        errorArea.setText(state.getErrorMessage());
        errorArea.setVisible(!state.getErrorMessage().isBlank());
        retryButton.setVisible(!state.isResultSaved());
        revalidate();
        repaint();
    }
}
