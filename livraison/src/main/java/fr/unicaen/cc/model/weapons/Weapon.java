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
     * Utilise l'arme sur une cible.
     * {@code user} peut être null pour une explosion (bombe/mine déclenchée).
     *
     * @param user   le combattant qui utilise l'arme (null pour une explosion)
     * @param model  le modèle du jeu (accès à la grille et aux combattants)
     * @param target la position cible
     * @return les combattants touchés (liste vide si aucun),
     *         ou null si l'action est refusée (dépôt impossible, cible invalide)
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
     * Portée maximale de l'arme (0 si l'arme n'a pas de notion de portée,
     * comme une bombe ou une mine).
     * @return la portée en nombre de cases
     */
    int getRange();

    /**
     * Indique si l'arme est visible par tous les combattants.
     * @return true si visible par tous, false si visible uniquement par son propriétaire
     */
    boolean isVisibleToAll();
}