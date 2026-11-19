package fr.unicaen.cc.model;

import fr.unicaen.cc.model.weapons.PlacedWeapon;

/**
 * Une case de la grille. Peut contenir un mur, une pastille d'énergie,
 * ou une arme déposée ({@link PlacedWeapon} : mine ou bombe).
 */
public class Cell {

    /** Indique si la case est un mur (infranchissable). */
    private boolean wall;

    /** Indique si la case contient une pastille d'énergie. */
    private boolean energyPellet;

    /** Arme posée sur la case, ou null. */
    private PlacedWeapon weaponOnGround;

    /**
     * Indique si la case est un mur.
     * @return true si la case est un mur
     */
    public boolean isWall() { return wall; }

    /**
     * Définit si la case est un mur.
     * @param wall true pour un mur, false sinon
     */
    public void setWall(boolean wall) { this.wall = wall; }

    /**
     * Indique si la case contient une pastille d'énergie.
     * @return true si une pastille est présente
     */
    public boolean hasEnergyPellet() { return energyPellet; }

    /**
     * Définit la présence d'une pastille d'énergie.
     * @param v true pour placer une pastille, false pour la retirer
     */
    public void setEnergyPellet(boolean v) { this.energyPellet = v; }

    /**
     * Retourne l'arme posée sur la case.
     * @return l'arme posée, ou null si la case est vide
     */
    public PlacedWeapon getWeaponOnGround() { return weaponOnGround; }

    /**
     * Place une arme sur la case (écrase l'éventuelle arme précédente).
     * @param w l'arme à poser
     */
    public void setWeaponOnGround(PlacedWeapon w) { this.weaponOnGround = w; }

    /**
     * Une case est franchissable si ce n'est pas un mur.
     * @return true si la case peut être occupée par un combattant
     */
    public boolean isWalkable() { return !wall; }
}