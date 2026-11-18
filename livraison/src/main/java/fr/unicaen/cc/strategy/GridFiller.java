package fr.unicaen.cc.strategy;

import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.model.Grid;

import java.util.List;

/**
 * Strategy pour remplir la grille initiale (murs, pastilles, positions).
 * Permet d'introduire différentes stratégies de génération sans modifier
 * le moteur du jeu.
 */
public interface GridFiller {

    /**
     * Remplit la grille et crée les combattants.
     * @param grid la grille à remplir
     * @param nbCombatants le nombre de combattants à créer
     * @return la liste des combattants créés
     */
    List<Combatant> fill(Grid grid, int nbCombatants);
}