package fr.unicaen.cc.strategy;

import fr.unicaen.cc.model.Combatant;
import fr.unicaen.cc.proxy.GameModelProxy;

public interface RobotStrategy {
    Action decideAction(Combatant currentCombatant, GameModelProxy proxy);
}