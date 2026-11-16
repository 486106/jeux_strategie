package fr.unicaen.cc.model.weapons;

import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.model.GameModel;
import fr.unicaen.cc.model.Position;

public interface Weapon {
    void use(Combatant user, GameModel model, Position target);
    String getName();

    /** Propriétaire de l'arme une fois posée (null si pas encore posée). */
    Combatant getOwner();
    void setOwner(Combatant owner);

    /** L'arme est-elle visible par tous les combattants ? */
    boolean isVisibleToAll();
}