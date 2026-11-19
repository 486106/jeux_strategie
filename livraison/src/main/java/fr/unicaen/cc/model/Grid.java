package fr.unicaen.cc.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Grille 2D contenant des cellules et la liste des combattants.
 * Convention : cells[ligne][colonne], donc getX() = ligne, getY() = colonne.
 */
public class Grid {

    /** Nombre de lignes de la grille. */
    private final int nbLignes;

    /** Nombre de colonnes de la grille. */
    private final int nbColonnes;

    /** Matrice des cellules. */
    private final Cell[][] cells;

    /** Liste des combattants présents sur la grille. */
    private final List<Combatant> combatants = new ArrayList<>();

    /**
     * Construit une grille de dimensions données, initialisée avec des cellules vides.
     * @param nbLignes le nombre de lignes
     * @param nbColonnes le nombre de colonnes
     */
    public Grid(int nbLignes, int nbColonnes) {
        this.nbLignes = nbLignes;
        this.nbColonnes = nbColonnes;
        this.cells = new Cell[nbLignes][nbColonnes];
        for (int l = 0; l < nbLignes; l++)
            for (int c = 0; c < nbColonnes; c++)
                cells[l][c] = new Cell();
    }

    /**
     * Retourne le nombre de lignes (hauteur).
     * @return la hauteur de la grille
     */
    public int getHeight() { return nbLignes; }

    /**
     * Retourne le nombre de colonnes (largeur).
     * @return la largeur de la grille
     */
    public int getWidth() { return nbColonnes; }

    /**
     * Vérifie qu'une position est à l'intérieur de la grille.
     * @param p la position à tester
     * @return true si la position est dans les bornes
     */
    public boolean isInside(Position p) {
        return p.getX() >= 0 && p.getX() < nbLignes
            && p.getY() >= 0 && p.getY() < nbColonnes;
    }

    /**
     * Retourne la cellule à une position donnée.
     * @param p la position
     * @return la cellule correspondante
     * @throws IllegalArgumentException si la position est hors grille
     */
    public Cell getCell(Position p) {
        if (!isInside(p)) throw new IllegalArgumentException("Hors grille : " + p);
        return cells[p.getX()][p.getY()];
    }

    /**
     * Retourne la liste des combattants de la grille.
     * @return la liste des combattants
     */
    public List<Combatant> getCombatants() { return combatants; }

    /**
     * Ajoute un combattant à la grille.
     * @param c le combattant à ajouter
     */
    public void addCombatant(Combatant c) { combatants.add(c); }

    /**
     * Retourne le combattant vivant présent à une position donnée.
     * @param p la position
     * @return le combattant, ou null si aucun
     */
    public Combatant getCombatantAt(Position p) {
        for (Combatant c : combatants)
            if (c.isAlive() && c.getPosition().equals(p)) return c;
        return null;
    }

    /**
     * Vérifie qu'une case est libre (dans la grille, non-mur, sans combattant).
     * @param p la position
     * @return true si la case est libre
     */
    public boolean isFree(Position p) {
        return isInside(p) && getCell(p).isWalkable() && getCombatantAt(p) == null;
    }

    /**
     * Retourne les voisins libres selon un 4-voisinage (haut, bas, gauche, droite).
     * @param p la position de départ
     * @return la liste des positions voisines libres
     */
    public List<Position> getFreeNeighbors(Position p) {
        List<Position> res = new ArrayList<>();
        int[] dLigne   = {-1, 1, 0, 0};
        int[] dColonne = {0, 0, -1, 1};
        for (int i = 0; i < 4; i++) {
            Position n = p.translate(dLigne[i], dColonne[i]);
            if (isFree(n)) res.add(n);
        }
        return res;
    }

    /**
     * Retourne les voisins libres selon un 8-voisinage (carré de 3x3 autour de p).
     * @param p la position de départ
     * @return la liste des positions voisines libres
     */
    public List<Position> getFree8Neighbors(Position p) {
        List<Position> res = new ArrayList<>();
        // On parcourt un carré de -1 à 1
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                // On ignore la case centrale (0,0) qui est le joueur lui-même
                if (dx == 0 && dy == 0) continue;

                Position n = p.translate(dx, dy);
                if (isFree(n)) res.add(n);
            }
        }
        return res;
    }
}