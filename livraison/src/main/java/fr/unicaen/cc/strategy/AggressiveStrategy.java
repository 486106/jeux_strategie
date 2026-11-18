package fr.unicaen.cc.strategy;

import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.model.Position;
import fr.unicaen.cc.model.weapons.Bomb;
import fr.unicaen.cc.model.weapons.HorizontalShot;
import fr.unicaen.cc.model.weapons.VerticalShot;
import fr.unicaen.cc.model.weapons.Weapon;
import fr.unicaen.cc.proxy.GameModelProxy;
import fr.unicaen.cc.model.GameParameters;
import java.util.List;

/**
 * Stratégie agressive : recherche l'ennemi le plus proche, tire si aligné et
 * à portée, sinon pose une bombe à proximité, et en dernier recours se
 * rapproche. Se rabat sur l'attente si aucune action n'est possible.
 */
public class AggressiveStrategy implements RobotStrategy {

    /**
     * Décide l'action à exécuter pour attaquer au mieux l'ennemi le plus proche.
     * @param currentCombatant le combattant dont c'est le tour
     * @param proxy le proxy du modèle pour ce combattant
     * @return l'action choisie
     */
    @Override
    public Action decideAction(Combatant currentCombatant, GameModelProxy proxy) {
        Combatant target = findClosestEnemy(currentCombatant, proxy);
        if (target == null) return Action.waitAction();

        Position myPos = currentCombatant.getPosition();
        Position tPos = target.getPosition();

        // Convention : getX() = LIGNE, getY() = COLONNE
        boolean sameLine   = myPos.getX() == tPos.getX();  // même ligne
        boolean sameColumn = myPos.getY() == tPos.getY();  // même colonne

        boolean inRangeH = sameLine
                && Math.abs(myPos.getY() - tPos.getY()) <= GameParameters.SHOT_RANGE;
        boolean inRangeV = sameColumn
                && Math.abs(myPos.getX() - tPos.getX()) <= GameParameters.SHOT_RANGE;

        // 1. Tirer si possible ET si l'arme est disponible
        if (inRangeH && hasWeapon(currentCombatant, HorizontalShot.class))
            return Action.shootH(tPos);
        if (inRangeV && hasWeapon(currentCombatant, VerticalShot.class))
            return Action.shootV(tPos);

        // 2. Sinon : poser une bombe près de l'ennemi si on en a
        if (hasWeapon(currentCombatant, Bomb.class) && myPos.distanceTo(tPos) <= 3) {
            int dLigne   = Integer.signum(tPos.getX() - myPos.getX());
            int dColonne = Integer.signum(tPos.getY() - myPos.getY());
            Position drop = myPos.translate(dLigne, dColonne);

            // On utilise la méthode qui vérifie les 8 cases voisines
            if (proxy.getFree8Neighbors(myPos).contains(drop))
                return Action.bomb(drop);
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
     * Indique si un combattant possède au moins une arme du type demandé.
     * @param c le combattant
     * @param type la classe d'arme recherchée
     * @return true si l'arme est disponible
     */
    private boolean hasWeapon(Combatant c, Class<? extends Weapon> type) {
        for (Weapon w : c.getWeapons()) if (type.isInstance(w)) return true;
        return false;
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