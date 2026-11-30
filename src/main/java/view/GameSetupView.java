package view;

import java.awt.Component;
import java.awt.GridLayout;
import java.text.ParseException;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;


public final class GameSetupView {

    private GameSetupView() {
    }

    public static Integer showDialog(Component parent) {
        JSpinner cardsSpinner = new JSpinner(
                new SpinnerNumberModel(7, 4, 15, 1)
        );

        JPanel panel = new JPanel(new GridLayout(2, 2, 12, 12));
        panel.add(new JLabel("Number of bots:"));
        panel.add(new JLabel("3"));
        panel.add(new JLabel("Initial Cards per player:"));
        panel.add(cardsSpinner);

        while (true) {
            int result = JOptionPane.showConfirmDialog(
                    parent,
                    panel,
                    "Game Setup",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return null;
            }

            try {
                cardsSpinner.commitEdit();
                return ((Number) cardsSpinner.getValue()).intValue();
            }
            catch (ParseException exception) {
                JOptionPane.showMessageDialog(
                        parent,
                        "please enter a whole number between 4 and 15.",
                        "Invalid hand size",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
}
