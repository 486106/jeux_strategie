package fr.unicaen.cc.model.weapons;

import java.util.ArrayList;
import java.util.List;

import fr.unicaen.cc.model.Cell;
import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.model.GameModel;
import fr.unicaen.cc.model.Position;

/**
 * Mine posée sur la grille, qui explose lorsqu'un combattant se place dessus.
 */
public class Mine extends PlacedWeapon {

    /** Dégâts infligés par l'explosion. */
    private final int damage;

    /**
     * Construit une mine.
     * @param damage les dégâts de l'explosion
     * @param visibleToAll true si la mine est visible par tous
     */
    public Mine(int damage, boolean visibleToAll) {
        super(visibleToAll);
        this.damage = damage;
    }

    /**
     * Pose la mine (si user et target non nuls) ou la fait exploser (si user null).
     * @param user le combattant qui pose la mine, ou null pour une explosion
     * @param model le modèle du jeu
     * @param target la position cible
     * @return la liste des combattants touchés
     */
 @Override
public List<Combatant> use(Combatant user, GameModel model, Position target) {
    List<Combatant> touched = new ArrayList<>();

    // CAS 1 : Pose - retourne null si la pose échoue
    if (user != null && target != null) {
        if (!user.getPosition().isAdjacent8(target)) return null;
        if (!model.getGrid().isInside(target))       return null;
        Cell cell = model.getGrid().getCell(target);
        if (cell.getWeaponOnGround() != null)        return null;
        if (!cell.isWalkable())                      return null;
        if (model.getGrid().getCombatantAt(target) != null) return null;

        this.owner = user;
        cell.setWeaponOnGround(this);
        return touched;
    }

    // CAS 2 : Explosion - jamais null
    if (target != null) {
        Combatant c = model.applyDamageAt(target, damage);
        if (c != null) touched.add(c);
    }

    return touched;
}

    /**
     * Retourne le nom de l'arme.
     * @return "Mine"
     */
    @Override public String getName() { return "Mine"; }

    /**
     * Retourne les dégâts de la mine.
     * @return les dégâts
     */
    public int getDamage() { return damage; }
}