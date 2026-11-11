package fr.unicaen.cc.model;

import fr.unicaen.cc.model.weapons.PlacedWeapon;

/**
 * Une case de la grille. Peut contenir un mur, une pastille d'énergie,
 * ou une arme déposée ({@link PlacedWeapon} : mine ou bombe).
 */
public class Cell {
    private boolean wall;
    private boolean energyPellet;
    private PlacedWeapon weaponOnGround;

    public boolean isWall() { return wall; }
    public void setWall(boolean wall) { this.wall = wall; }

    public boolean hasEnergyPellet() { return energyPellet; }
    public void setEnergyPellet(boolean v) { this.energyPellet = v; }

    public PlacedWeapon getWeaponOnGround() { return weaponOnGround; }
    public void setWeaponOnGround(PlacedWeapon w) { this.weaponOnGround = w; }

    /** Une case est franchissable si ce n'est pas un mur. */
    public boolean isWalkable() { return !wall; }
}