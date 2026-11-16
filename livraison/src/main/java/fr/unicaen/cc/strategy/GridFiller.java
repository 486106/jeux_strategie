package fr.unicaen.cc.strategy;

import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.model.Grid;

import java.util.List;

/**
 * Strategy pour remplir la grille initiale (murs, pastilles, positions).
 */
public interface GridFiller {
    List<Combatant> fill(Grid grid, int nbCombatants);
}