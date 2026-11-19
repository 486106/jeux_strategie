package fr.unicaen.cc.model.weapons;

import java.util.List;

import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.model.GameModel;
import fr.unicaen.cc.model.Position;

/**
 * Interface commune à toutes les armes du jeu.
 */
public interface Weapon {

    /**
     * Utilise l'arme sur une cible donnée.
     * @param user le combattant qui utilise l'arme (peut être null pour une explosion)
     * @param model le modèle du jeu
     * @param target la position cible
     * @return la liste des combattants touchés (éventuellement vide)
     */
    List<Combatant> use(Combatant user, GameModel model, Position target);

    /**
     * Retourne le nom de l'arme.
     * @return le nom
     */
    String getName();

    /**
     * Retourne le propriétaire de l'arme une fois posée.
     * @return le propriétaire, ou null si l'arme n'est pas posée
     */
    Combatant getOwner();

    /**
     * Définit le propriétaire de l'arme.
     * @param owner le propriétaire
     */
    void setOwner(Combatant owner);

    /**
     * Indique si l'arme est visible par tous les combattants.
     * @return true si visible par tous, false si visible uniquement par son propriétaire
     */
    boolean isVisibleToAll();
}