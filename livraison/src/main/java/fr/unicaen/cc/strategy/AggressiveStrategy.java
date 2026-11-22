package fr.unicaen.cc.strategy;

import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.model.Position;
import fr.unicaen.cc.model.weapons.Bomb;
import fr.unicaen.cc.model.weapons.HorizontalShot;
import fr.unicaen.cc.model.weapons.VerticalShot;
import fr.unicaen.cc.model.weapons.Weapon;
import fr.unicaen.cc.proxy.GameModelProxy;
import java.util.List;

/**
 * Stratégie agressive : recherche l'ennemi le plus proche, tire si aligné et
 * à portée, sinon pose une bombe à proximité, et en dernier recours se
 * rapproche. Se rabat sur l'attente si aucune action n'est possible.
 */
public class AggressiveStrategy implements RobotStrategy {

@Override
public Action decideAction(Combatant currentCombatant, GameModelProxy proxy) {
    Combatant target = findClosestEnemy(currentCombatant, proxy);
    if (target == null) return Action.waitAction();

    Position myPos = currentCombatant.getPosition();
    Position tPos = target.getPosition();

    // Convention : getX() = LIGNE, getY() = COLONNE
    boolean sameLine   = myPos.getX() == tPos.getX();
    boolean sameColumn = myPos.getY() == tPos.getY();

    int distH = Math.abs(myPos.getY() - tPos.getY());
    int distV = Math.abs(myPos.getX() - tPos.getX());

    // 1. Tirer si possible, en respectant la portée RÉELLE de l'arme possédée
    Weapon h = findWeapon(currentCombatant, HorizontalShot.class);
    if (sameLine && h != null && distH > 0 && distH <= h.getRange())
        return Action.shootH(tPos);

    Weapon v = findWeapon(currentCombatant, VerticalShot.class);
    if (sameColumn && v != null && distV > 0 && distV <= v.getRange())
        return Action.shootV(tPos);

    // 2. Sinon : poser une bombe de sorte que sa zone d'explosion (3x3)
    //    couvre la cible, on s'assure que la case de dépôt soit adjacente-8 à la cible
    Weapon bomb = findWeapon(currentCombatant, Bomb.class);
    if (bomb != null) {
        // On cherche une case libre adjacente-8 à la cible ET au joueur
        for (Position drop : proxy.getFree8Neighbors(myPos)) {
            if (drop.isAdjacent8(tPos))
                return Action.bomb(drop);
        }
    }
    

    // 3. Sinon : se rapprocher
    List<Position> neighbors = proxy.getFreeNeighbors(myPos);
    Position best = null;
    int bestDist = Integer.MAX_VALUE;
    for (Position n : neighbors) {
        int d = n.distanceTo(tPos);
        if (d < bestDist) { bestDist = d; best = n; }
    }
    if (best != null) return Action.move(best);

    // 4. Rien à faire : attendre
    return Action.waitAction();
}

    /**
     * Retourne la première arme du type demandé possédée par le combattant,
     * ou null si aucune.
     * @param c le combattant
     * @param type la classe d'arme recherchée
     * @return l'arme trouvée, ou null
     */
    private Weapon findWeapon(Combatant c, Class<? extends Weapon> type) {
        for (Weapon w : c.getWeapons()) if (type.isInstance(w)) return w;
        return null;
    }

    /**
     * Cherche l'ennemi vivant le plus proche du combattant courant.
     * @param currentCombatant le combattant courant
     * @param proxy le proxy du modèle
     * @return l'ennemi le plus proche, ou null si aucun
     */
    private Combatant findClosestEnemy(Combatant currentCombatant, GameModelProxy proxy) {
        Combatant best = null;
        int bestDist = Integer.MAX_VALUE;
        for (Combatant c : proxy.getAliveCombatants()) {
            if (c == currentCombatant) continue;
            int d = currentCombatant.getPosition().distanceTo(c.getPosition());
            if (d < bestDist) { bestDist = d; best = c; }
        }
        return best;
    }

    
}