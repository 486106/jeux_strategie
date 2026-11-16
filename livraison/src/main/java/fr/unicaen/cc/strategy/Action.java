package fr.unicaen.cc.strategy;

import fr.unicaen.cc.model.Position;

public class Action {

    public enum Type { MOVE, SHOOT_H, SHOOT_V, DEPOSIT_MINE, DEPOSIT_BOMB, SHIELD, WAIT }

    private final Type type;
    private final Object payload;

    public Action(Type type, Object payload) {
        this.type = type;
        this.payload = payload;
    }

    public Type type() { return type; }
    public Object payload() { return payload; }

    public static Action move(Position p)    { return new Action(Type.MOVE, p); }
    public static Action shootH(Position p)  { return new Action(Type.SHOOT_H, p); }
    public static Action shootV(Position p)  { return new Action(Type.SHOOT_V, p); }
    public static Action mine(Position p)    { return new Action(Type.DEPOSIT_MINE, p); }
    public static Action bomb(Position p)    { return new Action(Type.DEPOSIT_BOMB, p); }
    public static Action shield()            { return new Action(Type.SHIELD, null); }
    public static Action waitAction()        { return new Action(Type.WAIT, null); }
}