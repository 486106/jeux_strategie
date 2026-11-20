package fr.unicaen.cc.strategy;

import fr.unicaen.cc.model.Position;

/**
 * Action décidée par une stratégie et appliquée par le contrôleur.
 * Une action possède un type et, selon le type, une charge utile (typiquement
 * une {@link Position} cible).
 */
public class Action {

    /**
     * Types d'actions disponibles dans le jeu.
     */
    public enum Type {
        /** Déplacement d'une case. */
        MOVE,
        /** Tir horizontal. */
        SHOOT_H,
        /** Tir vertical. */
        SHOOT_V,
        /** Dépôt d'une mine sur une case voisine. */
        DEPOSIT_MINE,
        /** Dépôt d'une bombe sur une case voisine. */
        DEPOSIT_BOMB,
        /** Activation du bouclier. */
        SHIELD,
        /** Attente (aucune dépense d'énergie). */       
        WAIT
    }

    /** Type de l'action. */
    private final Type type;

    /** Charge utile de l'action (Position pour les actions ciblées, null sinon). */
    private final Object payload;

    /**
     * Construit une action.
     * @param type le type de l'action
     * @param payload la charge utile (peut être null)
     */
    public Action(Type type, Object payload) {
        this.type = type;
        this.payload = payload;
    }

    /**
     * Retourne le type de l'action.
     * @return le type
     */
    public Type type() { return type; }

    /**
     * Retourne la charge utile de l'action.
     * @return la charge utile, ou null
     */
    public Object payload() { return payload; }

    /**
     * Crée une action de déplacement.
     * @param p la case cible
     * @return l'action
     */
    public static Action move(Position p)    { return new Action(Type.MOVE, p); }

    /**
     * Crée une action de tir horizontal.
     * @param p la cible du tir
     * @return l'action
     */
    public static Action shootH(Position p)  { return new Action(Type.SHOOT_H, p); }

    /**
     * Crée une action de tir vertical.
     * @param p la cible du tir
     * @return l'action
     */
    public static Action shootV(Position p)  { return new Action(Type.SHOOT_V, p); }

    /**
     * Crée une action de dépôt de mine.
     * @param p la case où poser la mine
     * @return l'action
     */
    public static Action mine(Position p)    { return new Action(Type.DEPOSIT_MINE, p); }

    /**
     * Crée une action de dépôt de bombe.
     * @param p la case où poser la bombe
     * @return l'action
     */
    public static Action bomb(Position p)    { return new Action(Type.DEPOSIT_BOMB, p); }

    /**
     * Crée une action d'activation du bouclier.
     * @return l'action
     */
    public static Action shield()            { return new Action(Type.SHIELD, null); }

    /**
     * Crée une action d'attente.
     * @return l'action
     */
    public static Action waitAction()        { return new Action(Type.WAIT, null); }
}