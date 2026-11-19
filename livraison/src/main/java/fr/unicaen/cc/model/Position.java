package fr.unicaen.cc.model;

import java.util.Objects;

/**
 * Représente une position (ligne, colonne) sur la grille. Immuable.
 *
 * Convention : getX() = LIGNE (axe vertical, croît vers le bas),
 *              getY() = COLONNE (axe horizontal, croît vers la droite).
 */
public final class Position {

    /** Ligne de la position (axe vertical). */
    private final int x;

    /** Colonne de la position (axe horizontal). */
    private final int y;

    /**
     * Construit une position à partir de sa ligne et de sa colonne.
     * @param ligne la ligne (coordonnée x)
     * @param colonne la colonne (coordonnée y)
     */
    public Position(int ligne, int colonne) {
        this.x = ligne;
        this.y = colonne;
    }

    /**
     * Retourne la ligne (axe vertical).
     * @return la ligne
     */
    public int getX() { return x; }

    /**
     * Retourne la colonne (axe horizontal).
     * @return la colonne
     */
    public int getY() { return y; }

    /**
     * Calcule la distance de Manhattan entre cette position et une autre.
     * @param other la position cible
     * @return la somme des différences absolues de ligne et de colonne
     */
    public int distanceTo(Position other) {
        return Math.abs(this.x - other.x) + Math.abs(this.y - other.y);
    }

    /**
     * Vérifie si l'autre position est sur une des 8 cases voisines
     * (distance de Chebyshev égale à 1).
     * @param other la position à tester
     * @return true si l'autre position est adjacente en 8-voisinage, false sinon
     */
    public boolean isAdjacent8(Position other) {
        int dx = Math.abs(this.x - other.x);
        int dy = Math.abs(this.y - other.y);
        return dx <= 1 && dy <= 1 && (dx + dy) > 0;
    }

    /**
     * Crée une nouvelle position décalée par rapport à celle-ci.
     * @param dLigne le décalage de ligne
     * @param dColonne le décalage de colonne
     * @return une nouvelle position translatée
     */
    public Position translate(int dLigne, int dColonne) {
        return new Position(x + dLigne, y + dColonne);
    }

    /**
     * Compare cette position à un autre objet pour l'égalité.
     * @param o l'objet à comparer
     * @return true si l'objet est une Position de mêmes coordonnées
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position p)) return false;
        return x == p.x && y == p.y;
    }

    /**
     * Calcule le code de hachage de la position.
     * @return un code de hachage cohérent avec equals
     */
    @Override
    public int hashCode() { return Objects.hash(x, y); }

    /**
     * Retourne une représentation textuelle de la position.
     * @return la chaîne "(ligne,colonne)"
     */
    @Override
    public String toString() { return "(" + x + "," + y + ")"; }
}