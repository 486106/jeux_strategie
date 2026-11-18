package fr.unicaen.cc.strategy;

import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.proxy.GameModelProxy;

/**
 * Strategy de décision d'un robot.
 * Chaque implémentation retourne l'action que le combattant courant doit
 * effectuer pendant son tour, en ne consultant le jeu qu'à travers le proxy
 * (donc uniquement ce qu'il a le droit de voir).
 */
public interface RobotStrategy {

    /**
     * Décide l'action à exécuter pour le combattant courant.
     * @param currentCombatant le combattant dont c'est le tour
     * @param proxy le proxy du modèle pour ce combattant
     * @return l'action choisie
     */
    Action decideAction(Combatant currentCombatant, GameModelProxy proxy);
}