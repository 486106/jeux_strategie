package fr.unicaen.cc.model;

import fr.unicaen.cc.model.weapons.Bomb;
import fr.unicaen.cc.model.weapons.HorizontalShot;
import fr.unicaen.cc.model.weapons.Mine;
import fr.unicaen.cc.model.weapons.VerticalShot;
import fr.unicaen.cc.model.weapons.Weapon;

import java.util.ArrayList;
import java.util.List;

/**
 * Un combattant : énergie, position, armes, bouclier.
 */
public class Combatant {

    /** Nom unique du combattant. */
    private final String name;

    /** Énergie courante. Un combattant meurt quand elle devient négative ou nulle. */
    private int energy;

    /** Position courante sur la grille. */
    private Position position;

    /** Liste des armes disponibles (munitions restantes). */
    private final List<Weapon> weapons = new ArrayList<>();

    /** Indique si le bouclier est actif pour le prochain tour. */
    private boolean shieldActive;

    /**
     * Construit un combattant.
     * @param name le nom du combattant
     * @param position la position initiale
     * @param energy l'énergie initiale
     */
    public Combatant(String name, Position position, int energy) {
        this.name = name;
        this.position = position;
        this.energy = energy;
    }

    /**
     * Retourne le nom du combattant.
     * @return le nom
     */
    public String getName() { return name; }

    /**
     * Retourne l'énergie courante.
     * @return l'énergie
     */
    public int getEnergy() { return energy; }

    /**
     * Retourne la position courante.
     * @return la position
     */
    public Position getPosition() { return position; }

    /**
     * Modifie la position du combattant.
     * @param p la nouvelle position
     */
    public void setPosition(Position p) { this.position = p; }

    /**
     * Retourne la liste des armes disponibles.
     * @return la liste des armes
     */
    public List<Weapon> getWeapons() { return weapons; }

    /**
     * Ajoute une arme à l'inventaire du combattant.
     * @param w l'arme à ajouter
     */
    public void addWeapon(Weapon w) { weapons.add(w); }

    /**
     * Indique si le bouclier est actif.
     * @return true si le bouclier est actif
     */
    public boolean isShieldActive() { return shieldActive; }

    /**
     * Définit l'état du bouclier.
     * @param v true pour activer, false pour désactiver
     */
    public void setShieldActive(boolean v) { this.shieldActive = v; }

    /**
     * Indique si le combattant est vivant.
     * @return true si l'énergie est strictement positive
     */
    public boolean isAlive() { return energy > 0; }

    /**
     * Inflige des dégâts en tenant compte du bouclier.
     * Le bouclier absorbe la totalité des dégâts et se désactive.
     * @param dmg les dégâts à infliger
     * @return true si le bouclier a absorbé les dégâts, false sinon
     */
    public boolean takeDamage(int dmg) {
        if (shieldActive) {
            shieldActive = false; // le bouclier ne tient qu'un tour
            return true;
        }
        energy -= dmg;
        return false;
    }

    /**
     * Fait gagner de l'énergie au combattant.
     * @param amount la quantité d'énergie à ajouter
     */
    public void gainEnergy(int amount) { energy += amount; }

    /**
     * Fait perdre de l'énergie au combattant.
     * @param amount la quantité d'énergie à retirer
     */
    public void loseEnergy(int amount) { energy -= amount; }
    
    /**
     * Inventaire des armes d'un combattant sous forme textuelle.
     *
     * @return la chaîne au format "H:x V:y B:z M:w"
     */
    public String getWeaponsSummary() {
        long h = weapons.stream().filter(w -> w instanceof HorizontalShot).count();
        long v = weapons.stream().filter(w -> w instanceof VerticalShot).count();
        long b = weapons.stream().filter(w -> w instanceof Bomb).count();
        long m = weapons.stream().filter(w -> w instanceof Mine).count();
        return "H:" + h + " V:" + v + " B:" + b + " M:" + m;
    }
    /**
     * Retourne une représentation textuelle du combattant.
     * @return "nom[énergie](ligne,colonne)"
     */
    @Override
    public String toString() {
        return name + "[" + energy + "]" + position;
    }

}