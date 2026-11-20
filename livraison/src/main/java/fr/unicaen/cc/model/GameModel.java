package fr.unicaen.cc.model;

import java.util.ArrayList;
import java.util.List;

import fr.unicaen.cc.model.weapons.Bomb;
import fr.unicaen.cc.model.weapons.Mine;
import fr.unicaen.cc.model.weapons.PlacedWeapon;
import fr.unicaen.cc.model.weapons.Weapon;

/**
 * Modèle principal : gère la grille, les combattants, les tours,
 * les explosions et la fin de partie. Complètement indépendant de la vue.
 */
public class GameModel {

    /** La grille du jeu. */
    private final Grid grid;

    /** La liste des combattants. */
    private final List<Combatant> combatants;

    /** Le numéro du tour courant. */
    private int turn;

    /**
     * Construit le modèle du jeu.
     * @param grid la grille
     * @param combatants la liste initiale des combattants
     */
    public GameModel(Grid grid, List<Combatant> combatants) {
        this.grid = grid;
        this.combatants = combatants;
        grid.getCombatants().addAll(combatants);
    }

    /**
     * Retourne la grille.
     * @return la grille
     */
    public Grid getGrid() { return grid; }

    /**
     * Retourne la liste de tous les combattants (vivants ou morts).
     * @return la liste des combattants
     */
    public List<Combatant> getCombatants() { return combatants; }

    /**
     * Retourne le numéro du tour courant.
     * @return le tour
     */
    public int getTurn() { return turn; }

    /**
     * Retourne la liste des combattants vivants.
     * @return la liste des combattants vivants
     */
    public List<Combatant> getAliveCombatants() {
        List<Combatant> alive = new ArrayList<>();
        for (Combatant c : combatants) if (c.isAlive()) alive.add(c);
        return alive;
    }

    /**
     * Indique si la partie est terminée (un seul survivant ou aucun).
     * @return true si la partie est finie
     */
    public boolean isGameOver() {
        return getAliveCombatants().size() <= 1;
    }

    /**
     * Retourne le gagnant de la partie.
     * @return le combattant gagnant, ou null si la partie n'est pas terminée
     */
    public Combatant getWinner() {
        List<Combatant> alive = getAliveCombatants();
        return alive.size() == 1 ? alive.get(0) : null;
    }

    /**
     * Déplace un combattant d'une case si possible.
     * Gère le ramassage de pastilles et le déclenchement de mines.
     * @param c le combattant à déplacer
     * @param target la position cible
     * @return true si le déplacement a réussi
     */
    public boolean move(Combatant c, Position target) {
        if (!c.isAlive()) return false;
        if (!c.getPosition().isAdjacent8(target) && !manhattanEqualsOne(c.getPosition(), target))
            return false;
        if (!grid.isFree(target)) return false;
        c.setPosition(target);
        c.loseEnergy(GameParameters.MOVE_COST);
        // Ramassage pastille
        Cell cell = grid.getCell(target);
        if (cell.hasEnergyPellet()) {
            cell.setEnergyPellet(false);
            c.gainEnergy(GameParameters.ENERGY_PELLET_VALUE);
        }
        // Déclenchement mine
        triggerMineIfAny(c);
        return true;
    }

    /**
     * Vérifie que la distance de Manhattan entre deux positions vaut 1.
     * @param a première position
     * @param b seconde position
     * @return true si distance == 1
     */
    private boolean manhattanEqualsOne(Position a, Position b) {
        return a.distanceTo(b) == 1;
    }

    /**
     * Utilise une arme appartenant au combattant.
     * @param c le combattant
     * @param w l'arme à utiliser
     * @param target la position cible
     * @return la liste des combattants touchés (vide si l'arme n'appartient pas à c)
     */
    public List<Combatant> useWeapon(Combatant c, Weapon w, Position target) {
        if (!c.getWeapons().contains(w)) return List.of();
        return w.use(c, this, target);
    }

    /**
     * Active le bouclier d'un combattant (coût en énergie).
     * @param c le combattant
     */
    public void activateShield(Combatant c) {
        c.setShieldActive(true);
        c.loseEnergy(GameParameters.SHIELD_COST);
    }

   /**
     * Action d'attente : ne fait rien (permet d'économiser son énergie,
     * (aucune dépense, aucun gain).
     * @param c le combattant
     */
    public void waitAction(Combatant c) {
        // Ne rien faire : aucune dépense, aucun gain d'énergie.
    }
    /**
     * Fin de tour : décrémente le compte à rebours des bombes et déclenche
     * les explosions arrivées à échéance.
     * @return la liste des événements (sous forme de texte) à journaliser
     */
    public List<String> endOfTurn() {
        List<String> events = new ArrayList<>();
        turn++;

        List<PlacedWeapon> toTrigger = new ArrayList<>();
        List<Position> positions = new ArrayList<>();

        for (int x = 0; x < grid.getHeight(); x++) {
            for (int y = 0; y < grid.getWidth(); y++) {
                Position p = new Position(x, y);
                PlacedWeapon w = grid.getCell(p).getWeaponOnGround();
                if (w instanceof Bomb b) {
                    b.tick();
                    if (b.hasExploded()) {
                        toTrigger.add(b);
                        positions.add(p);
                    } else {
                        events.add("Bombe en " + p + " : explose dans "
                                + b.getCountdown() + " tour(s)");
                    }
                }
            }
        }

        for (int i = 0; i < toTrigger.size(); i++) {
            PlacedWeapon w = toTrigger.get(i);
            Position p = positions.get(i);
            events.add("EXPLOSION bombe en " + p + " !");

            List<Combatant> touched = w.use(null, this, p);
            for (Combatant c : touched) {
                events.add("     * " + c.getName()
                        + " touché par la bombe -> énergie = " + c.getEnergy());
            }
            grid.getCell(p).setWeaponOnGround(null);
        }

        return events;
    }

    /**
     * Déclenche la mine présente sur la case du combattant, si elle existe.
     * @param c le combattant
     */
    private void triggerMineIfAny(Combatant c) {
        Cell cell = grid.getCell(c.getPosition());
        PlacedWeapon w = cell.getWeaponOnGround();
        if (w instanceof Mine) {
            w.use(null, this, c.getPosition());
            cell.setWeaponOnGround(null);
        }
    }

    /**
     * Applique des dégâts au combattant présent à la position donnée.
     * @param p la position
     * @param dmg les dégâts
     * @return le combattant touché, ou null si aucun
     */
    public Combatant applyDamageAt(Position p, int dmg) {
        Combatant c = grid.getCombatantAt(p);
        if (c != null) {
            c.takeDamage(dmg);
            return c;
        }
        return null;
    }
}