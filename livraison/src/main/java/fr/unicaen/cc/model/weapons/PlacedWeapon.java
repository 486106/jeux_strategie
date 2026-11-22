package fr.unicaen.cc.model.weapons;

import fr.unicaen.cc.model.Combatant;

/**
 * Classe abstraite pour les armes qui peuvent être posées sur la grille
 * (bombes et mines).
 */
public abstract class PlacedWeapon implements Weapon {

    /** Propriétaire de l'arme une fois posée. */
    protected Combatant owner;

    /** Indique si l'arme est visible par tous les combattants. */
    protected final boolean visibleToAll;

    /**
     * Construit une arme posée.
     * @param visibleToAll true si l'arme est visible par tous, false sinon
     */
    protected PlacedWeapon(boolean visibleToAll) {
        this.visibleToAll = visibleToAll;
    }

    /**
     * Retourne le propriétaire de l'arme.
     * @return le propriétaire, ou null
     */
    @Override public Combatant getOwner() { return owner; }

    /**
     * Définit le propriétaire de l'arme.
     * @param o le propriétaire
     */
    @Override public void setOwner(Combatant o) { this.owner = o; }
    /**
     * Les armes posées n'ont pas de portée de tir.
     * @return toujours 0
     */
    @Override public int getRange() { return 0; }
    /**
     * Indique si l'arme est visible par tous.
     * @return true si visible par tous
     */
    @Override public boolean isVisibleToAll() { return visibleToAll; }
}