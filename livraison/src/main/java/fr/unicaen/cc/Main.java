package fr.unicaen.cc;

import java.util.List;

import javax.swing.SwingUtilities;

import fr.unicaen.cc.controller.GameController;
import fr.unicaen.cc.factory.CombatantFactory;
import fr.unicaen.cc.factory.StandardCombatantFactory;
import fr.unicaen.cc.factory.TankCombatantFactory;
import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.model.GameModel;
import fr.unicaen.cc.model.GameParameters;
import fr.unicaen.cc.model.Grid;
import fr.unicaen.cc.proxy.GameModelProxy;
import fr.unicaen.cc.strategy.AggressiveStrategy;
import fr.unicaen.cc.strategy.GridFiller;
import fr.unicaen.cc.strategy.RandomGridFiller;
import fr.unicaen.cc.strategy.RandomStrategy;
import fr.unicaen.cc.strategy.RobotStrategy;
import fr.unicaen.cc.view.MainFrame;
import fr.unicaen.cc.view.PlayerView;

/**
 * Point d'entrée de l'application.
 * Assemble toutes les briques (grille, factory, filler, modèle, contrôleur,
 * stratégies, vues) et lance l'interface Swing.
 */
public class Main {

    /**
     * Lance une nouvelle partie avec quatre combattants (deux aléatoires,
     * deux agressifs), une fenêtre superviseur et une fenêtre par joueur.
     * @param args arguments ligne de commande (non utilisés)
     */
    public static void main(String[] args) {
        // 1. Grille
        Grid grid = new Grid(GameParameters.GRID_WIDTH, GameParameters.GRID_HEIGHT);
        List<CombatantFactory> factories = List.of(
                new TankCombatantFactory(),
                new StandardCombatantFactory()
        );
        long seed = System.nanoTime();
        System.out.println("Seed de la partie : " + seed);
        GridFiller filler = new RandomGridFiller(seed, factories);
        List<Combatant> combatants = filler.fill(grid, 4);

        // 3. Modèle
        GameModel model = new GameModel(grid, combatants);

        // 4. Contrôleur + stratégies
        GameController controller = new GameController(model);
        for (int i = 0; i < combatants.size(); i++) {
            RobotStrategy s = (i % 2 == 0)
                    ? new RandomStrategy(100 + i)
                    : new AggressiveStrategy();
            controller.setStrategy(combatants.get(i), s);
        }

        // 5. Vues
        SwingUtilities.invokeLater(() -> {
            new MainFrame(controller).setVisible(true);

            for (Combatant c : combatants) {
                GameModelProxy proxy = controller.getProxy(c);
                PlayerView pv = new PlayerView(proxy);
                controller.registerView(pv);
                pv.setVisible(true);
            }
        });
    }
}