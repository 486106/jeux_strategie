package fr.unicaen.cc.model;

/**
 * Constantes globales du jeu. Regroupées ici pour faciliter le paramétrage
 * et centraliser toutes les valeurs numériques du moteur.
 */
public final class GameParameters {

    /**
     * Constructeur privé pour empêcher l'instanciation de cette classe utilitaire.
     */
    private GameParameters() {}

    /** Largeur de la grille (nombre de colonnes). */
    public static final int GRID_WIDTH = 12;

    /** Hauteur de la grille (nombre de lignes). */
    public static final int GRID_HEIGHT = 12;

    /** Énergie initiale d'un combattant. */
    public static final int INITIAL_ENERGY = 100;

    /** Coût en énergie d'un déplacement. */
    public static final int MOVE_COST = 2;

    /** Coût en énergie de l'activation du bouclier. */
    public static final int SHIELD_COST = 5;

    /** Énergie récupérée en attendant. */
    public static final int WAIT_GAIN = 1;

    /** Dégâts infligés par un tir. */
    public static final int SHOT_DAMAGE = 15;

    /** Portée maximale d'un tir. */
    public static final int SHOT_RANGE = 4;

    /** Dégâts infligés par une bombe. */
    public static final int BOMB_DAMAGE = 25;

    /** Délai (en tours) avant explosion d'une bombe. */
    public static final int BOMB_DELAY = 3;

    /** Dégâts infligés par une mine. */
    public static final int MINE_DAMAGE = 20;

    /** Nombre de bombes par combattant. */
    public static final int DEFAULT_BOMB_COUNT = 2;

    /** Nombre de mines par combattant. */
    public static final int DEFAULT_MINE_COUNT = 2;

    /** Nombre de tirs horizontaux et verticaux par combattant. */
    public static final int DEFAULT_SHOT_COUNT = 5;

    /** Énergie rapportée par une pastille. */
    public static final int ENERGY_PELLET_VALUE = 10;

    /** Nombre de pastilles d'énergie sur la grille. */
    public static final int ENERGY_PELLET_COUNT = 6;

    /** Nombre de murs sur la grille. */
    public static final int WALL_COUNT = 15;
}