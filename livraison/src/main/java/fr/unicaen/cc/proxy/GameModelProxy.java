package fr.unicaen.cc.proxy;

import java.util.List;

import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.model.GameModel;
import fr.unicaen.cc.model.Position;
import fr.unicaen.cc.model.weapons.PlacedWeapon;
import fr.unicaen.cc.model.weapons.Weapon;

/**
 * Proxy du GameModel pour UN joueur.
 * Le joueur ne voit que ce qu'il a le droit de voir.
 * Les stratégies passent par ses méthodes, jamais par la grille brute.
 */
public class GameModelProxy {

    private final GameModel realModel;
    private final Combatant owner;

    public GameModelProxy(GameModel realModel, Combatant owner) {
        this.realModel = realModel;
        this.owner = owner;
    }

    public Combatant getOwner() { return owner; }
    public int getTurn() { return realModel.getTurn(); }
    public boolean isGameOver() { return realModel.isGameOver(); }
    public Combatant getWinner() { return realModel.getWinner(); }

    /** Liste des combattants vivants (tout le monde est visible par défaut). */
    public List<Combatant> getAliveCombatants() {
        return realModel.getAliveCombatants();
    }

    /** Dimensions de la grille : nécessaire aux vues pour dessiner. */
    public int getGridWidth()  { return realModel.getGrid().getWidth();  }
    public int getGridHeight() { return realModel.getGrid().getHeight(); }

    // ---- LECTURE FILTRÉE ----

    public boolean isWallAt(Position p) {
        return realModel.getGrid().getCell(p).isWall();
    }

    public boolean hasPelletAt(Position p) {
        return realModel.getGrid().getCell(p).hasEnergyPellet();
    }

    /** Arme au sol visible par ce joueur, ou null si invisible. */
    public PlacedWeapon getVisibleWeaponAt(Position p) {
        PlacedWeapon w = realModel.getGrid().getCell(p).getWeaponOnGround();
        if (w == null) return null;
        if (w.isVisibleToAll() || w.getOwner() == owner) return w;
        return null;
    }

    /**
     * Voisins libres autour d'une position : équivalent filtré de
     * Grid.getFreeNeighbors sans exposer la grille réelle.
     */
    public List<Position> getFreeNeighbors(Position p) {
        return realModel.getGrid().getFreeNeighbors(p);
    }

    public List<Position> getFree8Neighbors(Position p) {
        return realModel.getGrid().getFree8Neighbors(p);
    }

    // ---- ACTIONS (le proxy n'autorise que celles de son owner) ----

    public boolean move(Combatant c, Position target) {
        if (c != owner) return false;
        return realModel.move(c, target);
    }

    public void useWeapon(Combatant c, Weapon w, Position target) {
        if (c != owner) return;
        realModel.useWeapon(c, w, target);
    }

    public void activateShield(Combatant c) {
        if (c != owner) return;
        realModel.activateShield(c);
    }

    public void waitAction(Combatant c) {
        if (c != owner) return;
        realModel.waitAction(c);
    }
}