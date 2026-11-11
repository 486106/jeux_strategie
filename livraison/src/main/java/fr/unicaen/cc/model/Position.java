package fr.unicaen.cc.model;

import java.util.Objects;

/**
 * Représente une position (ligne, colonne) sur la grille.
 * Immuable.
 *
 * Convention : getX() = LIGNE (axe vertical, croît vers le bas),
 *              getY() = COLONNE (axe horizontal, croît vers la droite).
 */
public final class Position {
    private final int x;   // ligne
    private final int y;   // colonne

    public Position(int ligne, int colonne) {
        this.x = ligne;
        this.y = colonne;
    }

    /** Ligne (axe vertical). */
    public int getX() { return x; }

    /** Colonne (axe horizontal). */
    public int getY() { return y; }

    /** Distance de Manhattan. */
    public int distanceTo(Position other) {
        return Math.abs(this.x - other.x) + Math.abs(this.y - other.y);
    }

    /** Vérifie si l'autre position est sur une des 8 cases voisines (Chebyshev == 1). */
    public boolean isAdjacent8(Position other) {
        int dx = Math.abs(this.x - other.x);
        int dy = Math.abs(this.y - other.y);
        return dx <= 1 && dy <= 1 && (dx + dy) > 0;
    }

    public Position translate(int dLigne, int dColonne) {
        return new Position(x + dLigne, y + dColonne);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position p)) return false;
        return x == p.x && y == p.y;
    }

    @Override
    public int hashCode() { return Objects.hash(x, y); }

    @Override
public String toString() { return "("+x + "," + y + ")"; }
}