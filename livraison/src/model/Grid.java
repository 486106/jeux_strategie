package fr.unicaen.cc.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Grille 2D contenant des cellules et la liste des combattants.
 * Convention : cells[ligne][colonne], donc getX() = ligne, getY() = colonne.
 */
public class Grid {
    private final int nbLignes;
    private final int nbColonnes;
    private final Cell[][] cells;
    private final List<Combatant> combatants = new ArrayList<>();

    public Grid(int nbLignes, int nbColonnes) {
        this.nbLignes = nbLignes;
        this.nbColonnes = nbColonnes;
        this.cells = new Cell[nbLignes][nbColonnes];
        for (int l = 0; l < nbLignes; l++)
            for (int c = 0; c < nbColonnes; c++)
                cells[l][c] = new Cell();
    }

    public int getHeight()  { return nbLignes;   }  // conservé pour compat (nb lignes)
    public int getWidth() { return nbColonnes; }  // conservé pour compat (nb colonnes)

    public boolean isInside(Position p) {
        return p.getX() >= 0 && p.getX() < nbLignes
            && p.getY() >= 0 && p.getY() < nbColonnes;
    }

    public Cell getCell(Position p) {
        if (!isInside(p)) throw new IllegalArgumentException("Hors grille : " + p);
        return cells[p.getX()][p.getY()];
    }

    public List<Combatant> getCombatants() { return combatants; }
    public void addCombatant(Combatant c) { combatants.add(c); }

    public Combatant getCombatantAt(Position p) {
        for (Combatant c : combatants)
            if (c.isAlive() && c.getPosition().equals(p)) return c;
        return null;
    }

    public boolean isFree(Position p) {
        return isInside(p) && getCell(p).isWalkable() && getCombatantAt(p) == null;
    }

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