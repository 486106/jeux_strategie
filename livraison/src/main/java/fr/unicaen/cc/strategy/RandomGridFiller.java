package fr.unicaen.cc.strategy;

import fr.unicaen.cc.factory.CombatantFactory;
import fr.unicaen.cc.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Remplit la grille aléatoirement : murs, pastilles, positions des combattants.
 */
public class RandomGridFiller implements GridFiller {
    private final Random rng;
    private final CombatantFactory factory;

    public RandomGridFiller(long seed, CombatantFactory factory) {
        this.rng = new Random(seed);
        this.factory = factory;
    }

    @Override
    public List<Combatant> fill(Grid grid, int nbCombatants) {
        // Murs
        int placed = 0;
        while (placed < GameParameters.WALL_COUNT) {
            Position p = randomPosition(grid);
            if (!grid.getCell(p).isWall()) {
                grid.getCell(p).setWall(true);
                placed++;
            }
        }
        // Pastilles
        placed = 0;
        while (placed < GameParameters.ENERGY_PELLET_COUNT) {
            Position p = randomPosition(grid);
            if (!grid.getCell(p).isWall() && !grid.getCell(p).hasEnergyPellet()) {
                grid.getCell(p).setEnergyPellet(true);
                placed++;
            }
        }
        // Combattants
        List<Combatant> combatants = new ArrayList<>();
        for (int i = 0; i < nbCombatants; i++) {
            Position p;
            do { p = randomPosition(grid); } while (!grid.isFree(p));
            Combatant c = factory.create("Joueur" + (i + 1), p);
            combatants.add(c);
            grid.addCombatant(c);
        }
        return combatants;
    }

   private Position randomPosition(Grid grid) {
    // getHeight() = nb lignes, getWidth() = nb colonnes (voir Grid)
    int ligne   = rng.nextInt(grid.getHeight());
    int colonne = rng.nextInt(grid.getWidth());
    return new Position(ligne, colonne);
}
}