package fr.unicaen.cc.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Font;
import java.awt.FontMetrics;
import javax.swing.JPanel;

import fr.unicaen.cc.model.Cell;
import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.model.GameModel;
import fr.unicaen.cc.model.Grid;
import fr.unicaen.cc.model.Position;
import fr.unicaen.cc.model.weapons.Bomb;
import fr.unicaen.cc.model.weapons.PlacedWeapon;
import fr.unicaen.cc.proxy.GameModelProxy;

/**
 * Composant Swing affichant la grille.
 */
public class GridView extends JPanel {

    private final GameModel model;
    private final GameModelProxy proxy;
    private final boolean fullView;

    /**
     * Construit une vue complète de la grille (superviseur).
     * @param model le modèle réel du jeu
     */
    public GridView(GameModel model) {
        this.model = model;
        this.proxy = null;
        this.fullView = true;
        setPreferredSize(new Dimension(
                model.getGrid().getWidth() * 40,   // largeur écran = nb colonnes
                model.getGrid().getHeight()  * 40)); // hauteur écran = nb lignes
    }

    /**
     * Construit une vue partielle de la grille (un joueur).
     * @param proxy le proxy filtré pour ce joueur
     */

    public GridView(GameModelProxy proxy) {
        this.model = null;
        this.proxy = proxy;
        this.fullView = false;
        setPreferredSize(new Dimension(
                proxy.getGridWidth() * 40,   // largeur écran = nb colonnes
                proxy.getGridHeight()  * 40)); // hauteur écran = nb lignes
    }

    public void refresh() { repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (fullView) paintFull(g);
        else          paintPartial(g);
    }

    // ---------- Vue complète ----------
    private void paintFull(Graphics g) {
        Grid grid = model.getGrid();
        int cs = 40;
        for (int ligne = 0; ligne < grid.getHeight(); ligne++) {
            for (int col = 0; col < grid.getWidth(); col++) {
                Position p = new Position(ligne, col);
                Cell cell = grid.getCell(p);
                paintCell(g, ligne, col, cs,
                        cell.isWall(),
                        cell.hasEnergyPellet());
                PlacedWeapon w = cell.getWeaponOnGround();
                if (w != null) paintWeapon(g, w, ligne, col, cs);
            }
        }
        for (Combatant c : model.getAliveCombatants())
            paintCombatant(g, c, c.getPosition(), cs, false);
    }

    // ---------- Vue partielle via proxy ----------
    private void paintPartial(Graphics g) {
        int cs = 40;
        Combatant owner = proxy.getOwner();
        for (int ligne = 0; ligne < proxy.getGridHeight(); ligne++) {
            for (int col = 0; col < proxy.getGridWidth(); col++) {
                Position p = new Position(ligne, col);
                paintCell(g, ligne, col, cs,
                        proxy.isWallAt(p),
                        proxy.hasPelletAt(p));
                PlacedWeapon w = proxy.getVisibleWeaponAt(p);
                if (w != null) paintWeapon(g, w, ligne, col, cs);
            }
        }
        for (Combatant c : proxy.getAliveCombatants())
            paintCombatant(g, c, c.getPosition(), cs, c == owner);
    }

    // ---------- Helpers dessin ----------
    private void paintCell(Graphics g, int ligne, int col, int cs,
                           boolean wall, boolean pellet) {
        int gx = col  * cs;
        int gy = ligne * cs;
        if (wall)         g.setColor(Color.DARK_GRAY);
        else if (pellet)  g.setColor(new Color(255, 255, 150));
        else              g.setColor(Color.WHITE);
        g.fillRect(gx, gy, cs, cs);
        g.setColor(Color.LIGHT_GRAY);
        g.drawRect(gx, gy, cs, cs);
    }

    private void paintWeapon(Graphics g, PlacedWeapon w, int ligne, int col, int cs) {
        int gx = col  * cs;
        int gy = ligne * cs;
        g.setColor(w instanceof Bomb ? Color.RED : Color.ORANGE);
        g.fillOval(gx + 10, gy + 10, 20, 20);
        if (w instanceof Bomb b) {
            g.setColor(Color.BLACK);
            g.drawString(String.valueOf(b.getCountdown()),
                    gx + 15, gy + 25);
        }
    }

    private void paintCombatant(Graphics g, Combatant c, Position p,
                            int cs, boolean isOwner) {
    int gx = p.getY() * cs;
    int gy = p.getX() * cs;
    g.setColor(isOwner ? Color.BLUE : Color.GREEN);
    g.fillOval(gx + 5, gy + 5, cs - 10, cs - 10);
    if (c.isShieldActive()) {
        g.setColor(Color.CYAN);
        g.drawOval(gx + 2, gy + 2, cs - 4, cs - 4);
    }

    Font oldFont = g.getFont();         
    g.setFont(oldFont.deriveFont(9f));  
    String name = c.getName();
    FontMetrics fm = g.getFontMetrics();
    int maxWidth = cs - 4;               
    if (fm.stringWidth(name) > maxWidth) {
        while (name.length() > 1 && fm.stringWidth(name + "...") > maxWidth) {
            name = name.substring(0, name.length() - 1);
        }
        name = name + "...";
    }

    g.setColor(Color.BLACK);
    g.drawString(name, gx + 2, gy + 12);
    g.setFont(oldFont);                 
}
}