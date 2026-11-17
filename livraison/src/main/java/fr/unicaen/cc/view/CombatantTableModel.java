package fr.unicaen.cc.view;

import java.util.List;

import javax.swing.table.AbstractTableModel;

import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.model.GameModel;

/**
 * Modèle de JTable pour afficher les combattants.
 */
public class CombatantTableModel extends AbstractTableModel {
    private final GameModel model;
    private final String[] columns = {"Nom", "Énergie", "Position", "Armes", "Bouclier"};

    public CombatantTableModel(GameModel model) { this.model = model; }

    @Override public int getRowCount() { return model.getCombatants().size(); }
    @Override public int getColumnCount() { return columns.length; }
    @Override public String getColumnName(int col) { return columns[col]; }

    @Override
    public Object getValueAt(int row, int col) {
        List<Combatant> list = model.getCombatants();
        if (row >= list.size()) return "";
        Combatant c = list.get(row);
        return switch (col) {
            case 0 -> c.getName();
            case 1 -> c.getEnergy();
            case 2 -> c.getPosition().toString();
            case 3 -> c.getWeapons().size();
            case 4 -> c.isShieldActive() ? "Oui" : "Non";
            default -> "";
        };
    }

    public void refresh() { fireTableDataChanged(); }
}