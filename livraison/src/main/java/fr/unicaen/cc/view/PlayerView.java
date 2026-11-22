package fr.unicaen.cc.view;

import java.awt.BorderLayout;

import javax.swing.JFrame;

import fr.unicaen.cc.proxy.GameModelProxy;
/**
 * Fenêtre affichant la grille du point de vue d'un joueur.
 * Ne montre que ce que le proxy de ce joueur autorise à voir.
 */
public class PlayerView extends JFrame {
    private final GridView gridView;
    /**
     * Construit la fenêtre d'un joueur.
     * @param proxy le proxy filtré pour ce joueur
     */
    public PlayerView(GameModelProxy proxy) {
        super("Vue de " + proxy.getOwner().getName());
        this.gridView = new GridView(proxy);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        add(gridView, BorderLayout.CENTER);
        pack();
        setLocationByPlatform(true);
    }

    public void refresh() { gridView.refresh(); }
}