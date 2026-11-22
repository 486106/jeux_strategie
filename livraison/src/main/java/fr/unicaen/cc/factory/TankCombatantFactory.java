package fr.unicaen.cc.factory;

import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.model.Position;
import fr.unicaen.cc.model.weapons.*;

/** Combattant tank : beaucoup d'énergie, peu d'armes, peu de portée. */
public class TankCombatantFactory implements CombatantFactory {

    @Override
    public Combatant create(String name, Position position) {
        Combatant c = new Combatant(name, position, 150);  // +50% énergie
        c.addWeapon(new HorizontalShot(20, 2));            // dégâts +, portée -
        c.addWeapon(new VerticalShot(20, 2));
        c.addWeapon(new Bomb(25, 3, true));
        c.addWeapon(new Mine(20, false));
        return c;
    }
}