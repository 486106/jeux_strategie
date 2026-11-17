package fr.unicaen.cc.view;

import java.awt.BorderLayout;

import javax.swing.JFrame;

import fr.unicaen.cc.proxy.GameModelProxy;

public class PlayerView extends JFrame {
    private final GridView gridView;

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