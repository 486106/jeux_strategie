package fr.unicaen.cc.factory;

import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.model.Position;

/**
 * Factory Method pour créer différents types de combattants.
 */
public interface CombatantFactory {
    Combatant create(String name, Position position);
}