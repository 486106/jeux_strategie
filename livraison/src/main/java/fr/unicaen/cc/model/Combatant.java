package fr.unicaen.cc.model;

import fr.unicaen.cc.model.weapons.Weapon;

import java.util.ArrayList;
import java.util.List;

/**
 * Un combattant : énergie, position, armes, bouclier.
 */
public class Combatant {
    private final String name;
    private int energy;
    private Position position;
    private final List<Weapon> weapons = new ArrayList<>();
    private boolean shieldActive;

    public Combatant(String name, Position position, int energy) {
        this.name = name;
        this.position = position;
        this.energy = energy;
    }

    public String getName() { return name; }
    public int getEnergy() { return energy; }
    public Position getPosition() { return position; }
    public void setPosition(Position p) { this.position = p; }
    public List<Weapon> getWeapons() { return weapons; }
    public void addWeapon(Weapon w) { weapons.add(w); }
    public boolean isShieldActive() { return shieldActive; }
    public void setShieldActive(boolean v) { this.shieldActive = v; }

    public boolean isAlive() { return energy > 0; }

    /**
     * Inflige des dégâts en tenant compte du bouclier.
     * @return true si le bouclier a absorbé
     */
    public boolean takeDamage(int dmg) {
        if (shieldActive) {
            shieldActive = false; // le bouclier ne tient qu'un tour
            return true;
        }
        energy -= dmg;
        return false;
    }

    public void gainEnergy(int amount) { energy += amount; }
    public void loseEnergy(int amount) { energy -= amount; }

    @Override
    public String toString() {
        return name + "[" + energy + "]" + position;
    }
}
