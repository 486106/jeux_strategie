package fr.unicaen.cc.strategy;

import fr.unicaen.cc.factory.CombatantFactory;
import fr.unicaen.cc.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Remplit la grille aléatoirement : murs, pastilles, positions des combattants.
 * Utilise un générateur pseudo-aléatoire initialisé par une graine, ce qui
 * permet de reproduire une partie à l'identique.
 */
public class RandomGridFiller implements GridFiller {

    /** Générateur pseudo-aléatoire. */
    private final Random rng;

    /** Factory utilisée pour créer les combattants. */
    private final CombatantFactory factory;

    /**
     * Construit un remplisseur aléatoire.
     * @param seed la graine du générateur aléatoire
     * @param factory la factory de combattants
     */
    public RandomGridFiller(long seed, CombatantFactory factory) {
        this.rng = new Random(seed);
        this.factory = factory;
    }

    /**
     * Remplit la grille avec des murs, des pastilles, puis place les combattants.
     * @param grid la grille à remplir
     * @param nbCombatants le nombre de combattants à créer
     * @return la liste des combattants créés
     */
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

    /**
     * Tire une position aléatoire dans la grille.
     * @param grid la grille
     * @return une position tirée uniformément
     */
    private Position randomPosition(Grid grid) {
        // getHeight() = nb lignes, getWidth() = nb colonnes (voir Grid)
        int ligne   = rng.nextInt(grid.getHeight());
        int colonne = rng.nextInt(grid.getWidth());
        return new Position(ligne, colonne);
    }
}