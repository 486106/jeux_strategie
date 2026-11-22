package fr.unicaen.cc.model.weapons;

import java.util.ArrayList;
import java.util.List;

import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.model.GameModel;
import fr.unicaen.cc.model.Position;

/**
 * Tir horizontal : touche les combattants sur la même LIGNE (même x),
 * en faisant varier la COLONNE (y).
 */
public class HorizontalShot implements Weapon {

    /** Dégâts infligés par le tir. */
    private final int damage;

    /** Portée maximale du tir. */
    private final int range;

    /**
     * Construit un tir horizontal.
     * @param damage les dégâts infligés
     * @param range la portée maximale
     */
    public HorizontalShot(int damage, int range) {
        this.damage = damage;
        this.range = range;
    }

    /**
     * Tire horizontalement en direction de la cible.
     * @param user le tireur
     * @param model le modèle du jeu
     * @param target la position cible
     * @return la liste des combattants touchés
     */
    @Override
    public List<Combatant> use(Combatant user, GameModel model, Position target) {
        List<Combatant> touched = new ArrayList<>();

        if (user == null) return touched;  // Pas de tireur -> liste vide
        Position origin = user.getPosition();
        int dir = Integer.signum(target.getY() - origin.getY());
        if (dir == 0) return touched;      // Pas de direction -> liste vide

        for (int i = 1; i <= range; i++) {
            Position p = origin.translate(0, i * dir);

            // Si on sort de la grille -> on arrête
            if (!model.getGrid().isInside(p)) break;

            // Si c'est un mur -> on arrête
            if (model.getGrid().getCell(p).isWall()) break;

            // Si un combattant est là (et pas soi-même) -> on le touche et on arrête
            Combatant c = model.getGrid().getCombatantAt(p);
            if (c != null && c != user) {
                c.takeDamage(damage);
                touched.add(c);
                break;
            }
        }

        return touched;
    }
    /**
     * Retourne la portée du tir horizontal.
     * @return la portée en nombre de cases
     */
    @Override public int getRange() { return range; }

    /**
     * Retourne le nom de l'arme.
     * @return "TirHorizontal"
     */
    @Override public String getName() { return "TirHorizontal"; }

    /**
     * Retourne le propriétaire (non applicable pour un tir).
     * @return toujours null
     */
    @Override public Combatant getOwner() { return null; }

    /**
     * Définit le propriétaire (sans effet pour un tir).
     * @param o le propriétaire
     */
    @Override public void setOwner(Combatant o) { }

    /**
     * Un tir est toujours visible par tous.
     * @return toujours true
     */
    @Override public boolean isVisibleToAll() { return true; }
}