package fr.unicaen.cc.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import fr.unicaen.cc.controller.GameController;
import fr.unicaen.cc.model.Combatant;

/**
 * Fenêtre principale du jeu (vue complète).
 * Affiche la grille entière, la table des combattants et le journal des
 * actions, et permet de faire avancer la partie tour par tour.
 */
public class MainFrame extends JFrame {

    /** Le contrôleur du jeu. */
    private final GameController controller;

    /** La vue complète de la grille. */
    private final GridView gridView;

    /** Le modèle de table des combattants. */
    private final CombatantTableModel tableModel;

    /** Zone de texte affichant le journal des actions. */
    private final JTextArea logArea = new JTextArea(14, 40);

    /** Scroll pane entourant la zone de journal. */
    private final JScrollPane logScroll = new JScrollPane(logArea);

    /** Bouton de passage au tour suivant. */
    private final JButton nextButton = new JButton("Suivant");

    /**
     * Construit la fenêtre principale.
     * @param controller le contrôleur du jeu
     */
    public MainFrame(GameController controller) {
        super("Jeu de stratégie — Vue complète — Tour 0");
        this.controller = controller;
        this.gridView = new GridView(controller.getModel());
        this.tableModel = new CombatantTableModel(controller.getModel());

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(gridView, BorderLayout.CENTER);
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.EAST);
        

        JPanel south = new JPanel(new BorderLayout());
        nextButton.addActionListener(e -> onNextTurn());
        south.add(nextButton, BorderLayout.NORTH);

        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        logScroll.setPreferredSize(new Dimension(600, 200));
        south.add(logScroll, BorderLayout.CENTER);

        add(south, BorderLayout.SOUTH);

        // Rafraîchissement du journal à chaque nouvelle ligne
        controller.getLogger().setOnNewLine(() ->
            SwingUtilities.invokeLater(() -> {
                logArea.setText(controller.getLogger().getText());
                logArea.setCaretPosition(logArea.getDocument().getLength());
            }));

        pack();
        setLocationRelativeTo(null);
    }

    /**
     * Joue un tour, met à jour les vues et gère la fin de partie.
     */
    private void onNextTurn() {
        int turnBefore = controller.getModel().getTurn();
        controller.playTurn();
        int turnAfter = controller.getModel().getTurn();

        gridView.repaint();
        tableModel.refresh();
        controller.notifyViews();
        setTitle("Jeu de stratégie — Vue complète — Tour " + turnAfter);

        // Cas 1 : la partie était déjà terminée avant ce clic (sécurité)
        if (turnAfter == turnBefore) {
            controller.getLogger().log(
                " Le tour n'a pas avancé — partie probablement terminée.");
            disableNextButton();
            return;
        }

        // Cas 2 : la partie vient de se terminer
        if (controller.getModel().isGameOver()) {
            Combatant w = controller.getModel().getWinner();
            String msg = (w != null) ? "Gagnant : " + w.getName()
                                     : "Match nul";
            controller.getLogger().log(">>> FIN DE PARTIE -- " + msg);
            disableNextButton();
            JOptionPane.showMessageDialog(this, msg, "Fin de partie",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * Désactive le bouton « Suivant » et change son libellé.
     */
    private void disableNextButton() {
        nextButton.setEnabled(false);
        nextButton.setText("Partie terminée");
    }
}