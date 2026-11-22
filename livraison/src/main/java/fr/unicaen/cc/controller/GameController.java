package fr.unicaen.cc.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import fr.unicaen.cc.model.Cell;
import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.model.GameModel;
import fr.unicaen.cc.model.GameParameters;
import fr.unicaen.cc.model.Position;
import fr.unicaen.cc.model.weapons.Bomb;
import fr.unicaen.cc.model.weapons.HorizontalShot;
import fr.unicaen.cc.model.weapons.Mine;
import fr.unicaen.cc.model.weapons.VerticalShot;
import fr.unicaen.cc.model.weapons.Weapon;
import fr.unicaen.cc.proxy.GameModelProxy;
import fr.unicaen.cc.strategy.Action;
import fr.unicaen.cc.strategy.RobotStrategy;
import fr.unicaen.cc.view.PlayerView;

/**
 * Contrôleur principal du jeu : orchestre le déroulement des tours,
 * applique les actions décidées par les stratégies et notifie les vues.
 */
public class GameController {

    /** Le modèle du jeu. */
    private final GameModel model;

    /** Stratégies associées à chaque combattant. */
    private final Map<Combatant, RobotStrategy> strategies = new HashMap<>();

    /** Proxies associés à chaque combattant. */
    private final Map<Combatant, GameModelProxy> proxies = new HashMap<>();

    /** Vues par joueur à rafraîchir. */
    private final List<PlayerView> views = new ArrayList<>();

    /** Journal texte des actions. */
    private final GameLogger logger = new GameLogger();

    /**
     * Construit un contrôleur pour un modèle donné.
     * Un proxy est créé pour chaque combattant.
     * @param model le modèle du jeu
     */
    public GameController(GameModel model) {
        this.model = model;
        for (Combatant c : model.getCombatants()) {
            proxies.put(c, new GameModelProxy(model, c));
        }
    }

    /**
     * Associe une stratégie à un combattant.
     * @param c le combattant
     * @param s la stratégie
     */
    public void setStrategy(Combatant c, RobotStrategy s) { strategies.put(c, s); }

    /**
     * Retourne le modèle du jeu.
     * @return le modèle
     */
    public GameModel getModel() { return model; }

    /**
     * Retourne le proxy associé à un combattant.
     * @param c le combattant
     * @return le proxy
     */
    public GameModelProxy getProxy(Combatant c) { return proxies.get(c); }

    /**
     * Retourne le journal texte.
     * @return le journal
     */
    public GameLogger getLogger() { return logger; }

    /**
     * Enregistre une vue à notifier à chaque tour.
     * @param v la vue
     */
    public void registerView(PlayerView v) { views.add(v); }

    /**
     * Notifie toutes les vues enregistrées.
     */
    public void notifyViews() { for (PlayerView v : views) v.refresh(); }

    /**
     * Joue un tour complet : chaque combattant vivant décide et exécute une action.
     * Gère la journalisation et la fin de tour.
     */
    public void playTurn() {
        if (model.isGameOver()) {
            logger.log(">>> Partie terminée. Aucune action supplémentaire.");
            return;
        }

        logger.startTurn(model.getTurn() + 1);

        // Ordre de jeu : on prend les vivants dans l'ordre initial
        List<Combatant> alive = model.getAliveCombatants();
        logger.log("Ordre de jeu : " + namesOf(alive));

        for (Combatant c : alive) {
            if (!c.isAlive()) {
                logger.log("[" + c.getName() + "] déjà mort, sauté.");
                continue;
            }
            RobotStrategy s = strategies.get(c);
            if (s == null) {
                logger.log("[" + c.getName() + "] pas de stratégie, sauté.");
                continue;
            }
            int energyBefore = c.getEnergy();
            Action action = s.decideAction(c, proxies.get(c));
            logger.log("[" + c.getName() + "] décide : " + describeAction(action));
            applyAction(c, action);
            int energyAfter = c.getEnergy();
            if (energyAfter != energyBefore) {
                logger.log("     -> énergie " + energyBefore + " -> " + energyAfter
                        + (energyAfter > energyBefore
                           ? " (+" + (energyAfter - energyBefore) + ")"
                           : " (" + (energyAfter - energyBefore) + ")"));
            }
            if (!c.isAlive()) {
                logger.log("     -- " + c.getName() + " est mort !");
            }
        }

        List<String> endEvents = model.endOfTurn();
        for (String ev : endEvents) {
            logger.log("  " + ev);
        }
        logger.log("Survivants : " + stateOf(model.getAliveCombatants()));
        logger.endTurn(model.getTurn());
    }

    // ---------- Application d'une action ----------

    /**
     * Applique une action décidée par un combattant.
     * @param c le combattant
     * @param action l'action à appliquer
     */
private void applyAction(Combatant c, Action action) {
    if (action == null) return;
    GameModelProxy proxy = proxies.get(c);   // <- le proxy de CE combattant
    if (proxy == null) return;

    switch (action.type()) {
        case MOVE -> {
            Position target = (Position) action.payload();
            Cell cell = model.getGrid().getCell(target);
            boolean hadPellet = cell.hasEnergyPellet();
            boolean hadMine   = cell.getWeaponOnGround() instanceof Mine;

            if (proxy.move(c, target)) {
                logger.log("     -> déplacement réussi vers " + target);
                if (hadPellet)
                    logger.log("     * " + c.getName()
                            + " ramasse une pastille d'énergie (+"
                            + GameParameters.ENERGY_PELLET_VALUE + ")");
                if (hadMine)
                    logger.log("     MINE déclenchée sur " + target + " ! "
                            + c.getName() + " subit "
                            + GameParameters.MINE_DAMAGE + " dégats");
            } else {
                logger.log("     -> déplacement refusé (case occupée ou hors grille)");
            }
        }
        case SHOOT_H -> {
            Position target = (Position) action.payload();
            logger.log("     -> tir horizontal vers " + target);
            List<Combatant> hit = fireWeaponAndLog(c, proxy, HorizontalShot.class, target);
            if (hit.isEmpty()) logger.log("     -> aucun impact");
        }
        case SHOOT_V -> {
            Position target = (Position) action.payload();
            logger.log("     -> tir vertical vers " + target);
            List<Combatant> hit = fireWeaponAndLog(c, proxy, VerticalShot.class, target);
            if (hit.isEmpty()) logger.log("     -> aucun impact");
        }
        case DEPOSIT_MINE -> {
            Position target = (Position) action.payload();
            logger.log("     -> pose d'une MINE en " + target);
            fireWeaponAndLog(c, proxy, Mine.class, target);
        }
        case DEPOSIT_BOMB -> {
            Position target = (Position) action.payload();
            logger.log("     -> pose d'une BOMBE en " + target);
            fireWeaponAndLog(c, proxy, Bomb.class, target);
        }
        case SHIELD -> {
            logger.log("     -> bouclier activé");
            proxy.activateShield(c);
        }
        case WAIT -> {
            logger.log("     -> attend (économise son énergie)");
            proxy.waitAction(c);
        }
    }
}
 /**
 * Utilise la première arme du type demandé, via le proxy du combattant,
 * et journalise l'impact. L'arme est retirée de l'inventaire après usage.
 *
 * @param c      le combattant
 * @param proxy  le proxy du combattant (seule porte vers le modèle)
 * @param type   la classe d'arme recherchée
 * @param target la position cible
 * @return la liste des combattants touchés (éventuellement vide)
 */
private List<Combatant> fireWeaponAndLog(Combatant c,
                                         GameModelProxy proxy,
                                         Class<? extends Weapon> type,
                                         Position target) {
    for (Weapon w : new ArrayList<>(c.getWeapons())) {
        if (type.isInstance(w)) {
            List<Combatant> touched = proxy.useWeapon(c, w, target);

            // <- Échec de l'action : on ne consomme PAS l'arme
            if (touched == null) {
                logger.log("     -> action refusée (cible invalide ou case occupée), "
                        + "arme conservée");
                return List.of();
            }

            // Succès : on retire l'arme de l'inventaire
            c.getWeapons().remove(w);

            for (Combatant hit : touched) {
                logger.log("     * " + c.getName() + " touche " + hit.getName()
                        + " -> " + hit.getName()
                        + " énergie = " + hit.getEnergy());
            }
            return touched;
        }
    }
    logger.log("     -> pas de " + type.getSimpleName() + " disponible"
            + " (restant : " + describeStock(c) + ")");
    return List.of();
}
/**
     * Décrit l'inventaire d'armes d'un combattant.
     * @param c le combattant
     * @return une chaîne listant les munitions restantes par type
     */
    private String describeStock(Combatant c) {
        long h = c.getWeapons().stream().filter(w -> w instanceof HorizontalShot).count();
        long v = c.getWeapons().stream().filter(w -> w instanceof VerticalShot).count();
        long b = c.getWeapons().stream().filter(w -> w instanceof Bomb).count();
        long m = c.getWeapons().stream().filter(w -> w instanceof Mine).count();
        return "H=" + h + " V=" + v + " Bombe=" + b + " Mine=" + m;
    }

    // ---------- helpers de log ----------

    /**
     * Retourne une description textuelle d'une action.
     * @param a l'action
     * @return la description
     */
    private String describeAction(Action a) {
        if (a == null) return "rien";
        return a.type() + (a.payload() != null ? " " + a.payload() : "");
    }

    /**
     * Concatène les noms des combattants d'une liste.
     * @param list la liste de combattants
     * @return les noms séparés par des espaces
     */
    private String namesOf(List<Combatant> list) {
        StringBuilder sb = new StringBuilder();
        for (Combatant c : list) sb.append(c.getName()).append(" ");
        return sb.toString().trim();
    }

    /**
     * Décrit l'état (nom et énergie) des combattants d'une liste.
     * @param list la liste de combattants
     * @return la description
     */
    private String stateOf(List<Combatant> list) {
        StringBuilder sb = new StringBuilder();
        for (Combatant c : list)
            sb.append(c.getName()).append("(").append(c.getEnergy()).append(") ");
        return sb.toString().trim();
    }
}