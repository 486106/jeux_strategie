package fr.unicaen.cc.strategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.model.Position;
import fr.unicaen.cc.model.weapons.Bomb;
import fr.unicaen.cc.model.weapons.HorizontalShot;
import fr.unicaen.cc.model.weapons.Mine;
import fr.unicaen.cc.model.weapons.VerticalShot;
import fr.unicaen.cc.model.weapons.Weapon;
import fr.unicaen.cc.proxy.GameModelProxy;

/**
 * Stratégie aléatoire : choisit uniformément une action parmi celles
 * disponibles (déplacement, dépôt, tirs, bouclier, attente).
 * Stratégie de base (comparaison avec les stratégies évoluées).
 */
public class RandomStrategy implements RobotStrategy {

    /** Générateur pseudo-aléatoire. */
    private final Random rng;

    /**
     * Construit une stratégie aléatoire.
     * @param seed la graine du générateur
     */
    public RandomStrategy(long seed) { this.rng = new Random(seed); }

    /**
     * Choisit une action au hasard parmi celles possibles.
     * @param currentCombatant le combattant dont c'est le tour
     * @param proxy le proxy du modèle pour ce combattant
     * @return une action tirée uniformément
     */
    @Override
    public Action decideAction(Combatant currentCombatant, GameModelProxy proxy) {
        List<Position> neighbors = proxy.getFreeNeighbors(currentCombatant.getPosition());
        List<Position> neighbors8 = proxy.getFree8Neighbors(currentCombatant.getPosition());
        boolean hasH    = hasWeapon(currentCombatant, HorizontalShot.class);
        boolean hasV    = hasWeapon(currentCombatant, VerticalShot.class);
        boolean hasBomb = hasWeapon(currentCombatant, Bomb.class);
        boolean hasMine = hasWeapon(currentCombatant, Mine.class);

        List<Action> options = new ArrayList<>();
        if (!neighbors.isEmpty()) {
            options.add(Action.move(neighbors.get(rng.nextInt(neighbors.size()))));
        }
        if (!neighbors8.isEmpty()) {
            if (hasMine) options.add(Action.mine(neighbors8.get(rng.nextInt(neighbors8.size()))));
            if (hasBomb) options.add(Action.bomb(neighbors8.get(rng.nextInt(neighbors8.size()))));
        }

        Position me = currentCombatant.getPosition();

        // Tir horizontal : même LIGNE (x), on décale la COLONNE (y)
        if (hasH) options.add(Action.shootH(
                new Position(me.getX(),
                             me.getY() + (rng.nextBoolean() ? 1 : -1))));

        // Tir vertical : même COLONNE (y), on décale la LIGNE (x)
        if (hasV) options.add(Action.shootV(
                new Position(me.getX() + (rng.nextBoolean() ? 1 : -1),
                             me.getY())));

        options.add(Action.shield());
        options.add(Action.waitAction());

        return options.get(rng.nextInt(options.size()));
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
}