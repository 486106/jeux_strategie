package fr.unicaen.cc.model.weapons;

import fr.unicaen.cc.model.Combatant;

public abstract class PlacedWeapon implements Weapon {
    protected Combatant owner;
    protected final boolean visibleToAll;

    protected PlacedWeapon(boolean visibleToAll) {
        this.visibleToAll = visibleToAll;
    }

    @Override public Combatant getOwner() { return owner; }
    @Override public void setOwner(Combatant o) { this.owner = o; }
    @Override public boolean isVisibleToAll() { return visibleToAll; }
}