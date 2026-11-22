package fr.unicaen.cc.factory;

import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.model.Position;

/**
 * Factory Method pour créer différents types de combattants
 * (standard, tank).
 */
public interface CombatantFactory {

    /**
     * Crée un combattant du type voulu à une position donnée.
     *
     * @param name     le nom unique du combattant
     * @param position la position initiale sur la grille
     * @return un nouveau combattant configuré selon la factory
     */
    Combatant create(String name, Position position);
}