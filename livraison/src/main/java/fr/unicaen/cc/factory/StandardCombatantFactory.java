package fr.unicaen.cc.factory;

import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.model.GameParameters;
import fr.unicaen.cc.model.Position;
import fr.unicaen.cc.model.weapons.Bomb;
import fr.unicaen.cc.model.weapons.HorizontalShot;
import fr.unicaen.cc.model.weapons.Mine;
import fr.unicaen.cc.model.weapons.VerticalShot;
/**
 * Combattant standard : énergie et armes équilibrées
 * (profil de référence défini par GameParameters).
 */
public class StandardCombatantFactory implements CombatantFactory {

    @Override
    public Combatant create(String name, Position position) {
        Combatant c = new Combatant(name, position, GameParameters.INITIAL_ENERGY);

        for (int i = 0; i < GameParameters.DEFAULT_SHOT_COUNT; i++) {
            c.addWeapon(new HorizontalShot(GameParameters.SHOT_DAMAGE, GameParameters.SHOT_RANGE));
            c.addWeapon(new VerticalShot(GameParameters.SHOT_DAMAGE, GameParameters.SHOT_RANGE));
        }
        for (int i = 0; i < GameParameters.DEFAULT_BOMB_COUNT; i++) {
            c.addWeapon(new Bomb(GameParameters.BOMB_DAMAGE, GameParameters.BOMB_DELAY, true));
        }
        for (int i = 0; i < GameParameters.DEFAULT_MINE_COUNT; i++) {
            c.addWeapon(new Mine(GameParameters.MINE_DAMAGE, false));
        }
        return c;
    }
}