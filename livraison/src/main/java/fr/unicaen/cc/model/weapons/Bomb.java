package fr.unicaen.cc.model.weapons;

import java.util.ArrayList;
import java.util.List;

import fr.unicaen.cc.model.Cell;
import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.model.GameModel;
import fr.unicaen.cc.model.Position;

/**
 * Bombe posée sur la grille, qui explose après un certain nombre de tours
 * et touche les combattants situés sur les 8 cases voisines.
 */
public class Bomb extends PlacedWeapon {

    /** Dégâts infligés par l'explosion. */
    private final int damage;

    /** Nombre de tours restants avant explosion. */
    private int countdown;

    /**
     * Construit une bombe.
     * @param damage les dégâts de l'explosion
     * @param countdown le délai en tours avant explosion
     * @param visibleToAll true si la bombe est visible par tous
     */
    public Bomb(int damage, int countdown, boolean visibleToAll) {
        super(visibleToAll);
        this.damage = damage;
        this.countdown = countdown;
    }

    /**
     * Pose la bombe (si user et target non nuls) ou la fait exploser (si user null).
     * @param user le combattant qui pose la bombe, ou null pour une explosion
     * @param model le modèle du jeu
     * @param target la position cible
     * @return la liste des combattants touchés par l'explosion (vide à la pose)
     */
    @Override
public List<Combatant> use(Combatant user, GameModel model, Position target) {
    List<Combatant> touched = new ArrayList<>();

    // CAS 1 : Pose - retourne null si la pose échoue
    if (user != null && target != null) {
        if (!user.getPosition().isAdjacent8(target)) return null;   // cible non adjacente
        if (!model.getGrid().isInside(target))       return null;   // hors grille
        Cell cell = model.getGrid().getCell(target);
        if (cell.getWeaponOnGround() != null)        return null;   // arme déjà posée
        if (!cell.isWalkable())                      return null;   // mur
        if (model.getGrid().getCombatantAt(target) != null) return null; // case occupée

        this.owner = user;
        cell.setWeaponOnGround(this);
        return touched;   // pose réussie, personne touché
    }

    // CAS 2 : Explosion - jamais null
    if (target != null) {
        for (int dx = -1; dx <= 1; dx++)
            for (int dy = -1; dy <= 1; dy++) {
                Position p = target.translate(dx, dy);
                if (model.getGrid().isInside(p)) {
                    Combatant c = model.applyDamageAt(p, damage);
                    if (c != null) touched.add(c);
                }
            }
    }

    return touched;
}
    /**
     * Décrémente le compte à rebours de la bombe.
     */
    public void tick() { if (countdown > 0) countdown--; }

    /**
     * Indique si la bombe doit exploser.
     * @return true si le compte à rebours est arrivé à zéro
     */
    public boolean hasExploded() { return countdown <= 0; }

    /**
     * Retourne le compte à rebours restant.
     * @return le nombre de tours restants
     */
    public int getCountdown() { return countdown; }

    /**
     * Retourne le nom de l'arme avec son compte à rebours.
     * @return "Bomb(n)"
     */
    @Override public String getName() { return "Bomb(" + countdown + ")"; }
}