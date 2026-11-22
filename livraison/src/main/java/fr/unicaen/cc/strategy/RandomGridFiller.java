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
 *
 * Peut recevoir une ou plusieurs factories : les combattants sont alors
 * créés en alternant cycliquement entre les différentes factories, ce qui
 * permet de faire cohabiter des profils variés (tank, standard...).
 */
public class RandomGridFiller implements GridFiller {

    /** Générateur pseudo-aléatoire. */
    private final Random rng;

    /** Factories utilisées pour créer les combattants. */
    private final List<CombatantFactory> factories;

    /**
     * Construit un remplisseur aléatoire avec plusieurs factories.
     * Les combattants seront créés en alternant cycliquement parmi elles.
     *
     * @param seed      la graine du générateur aléatoire
     * @param factories la liste des factories de combattants (non vide)
     * @throws IllegalArgumentException si la liste est vide
     */
    public RandomGridFiller(long seed, List<CombatantFactory> factories) {
        if (factories == null || factories.isEmpty())
            throw new IllegalArgumentException("Au moins une factory requise");
        this.rng = new Random(seed);
        this.factories = List.copyOf(factories);
    }

    /**
     * Remplit la grille avec des murs, des pastilles, puis place les combattants.
     *
     * @param grid         la grille à remplir
     * @param nbCombatants le nombre de combattants à créer
     * @return la liste des combattants créés
     */
    @Override
    public List<Combatant> fill(Grid grid, int nbCombatants) {
        // --- Murs ---
        int placed = 0;
        while (placed < GameParameters.WALL_COUNT) {
            Position pos = randomPosition(grid);
            if (!grid.getCell(pos).isWall()) {
                grid.getCell(pos).setWall(true);
                placed++;
            }
        }

        // --- Pastilles d'énergie ---
        placed = 0;
        while (placed < GameParameters.ENERGY_PELLET_COUNT) {
            Position pos = randomPosition(grid);
            if (!grid.getCell(pos).isWall() && !grid.getCell(pos).hasEnergyPellet()) {
                grid.getCell(pos).setEnergyPellet(true);
                placed++;
            }
        }

        // --- Combattants ---
        List<Combatant> combatants = new ArrayList<>();
        for (int i = 0; i < nbCombatants; i++) {
            Position pos;
            do {
                pos = randomPosition(grid);
            } while (!grid.isFree(pos) || grid.getCell(pos).hasEnergyPellet());

            CombatantFactory factory = factories.get(i % factories.size());
            Combatant c = factory.create("Joueur" + (i + 1), pos);
            combatants.add(c);
            grid.addCombatant(c);
        }
        return combatants;
    }

    /**
     * Tire une position aléatoire dans la grille.
     *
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