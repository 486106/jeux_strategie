package fr.unicaen.cc;

import fr.unicaen.cc.factory.StandardCombatantFactory;
import fr.unicaen.cc.model.*;
import fr.unicaen.cc.model.weapons.*;
import fr.unicaen.cc.proxy.GameModelProxy;
import fr.unicaen.cc.strategy.Action;
import fr.unicaen.cc.strategy.AggressiveStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de non-régression du moteur de jeu.
 * Chaque test vérifie une règle du sujet ou un pattern clé (Proxy, Factory, Strategy).
 */
class GameTest {

    private Grid grid;
    private GameModel model;
    private Combatant alice;
    private Combatant bob;
    private GameModelProxy aliceProxy;

    @BeforeEach
    void setUp() {
        grid = new Grid(8, 8);
        alice = new Combatant("Alice", new Position(0, 0), 100);
        bob   = new Combatant("Bob",   new Position(7, 7), 100);
        model = new GameModel(grid, new ArrayList<>(List.of(alice, bob)));
        aliceProxy = new GameModelProxy(model, alice);
    }

    // ---- Règles de déplacement ----

    @Test
    void moveToAdjacentFreeCellSucceedsAndCostsEnergy() {
        assertTrue(model.move(alice, new Position(0, 1)));
        assertEquals(new Position(0, 1), alice.getPosition());
        assertEquals(100 - GameParameters.MOVE_COST, alice.getEnergy());
    }

    @Test
    void moveFailsOntoWallOrOccupiedCell() {
        grid.getCell(new Position(0, 1)).setWall(true);
        Combatant carol = new Combatant("Carol", new Position(0, 2), 100);
        grid.addCombatant(carol);
        assertFalse(model.move(alice, new Position(0, 1))); // mur
        assertFalse(model.move(alice, new Position(0, 2))); // occupé
    }

    @Test
    void moveOntoPelletRestoresEnergy() {
        grid.getCell(new Position(0, 1)).setEnergyPellet(true);
        model.move(alice, new Position(0, 1));
        assertFalse(grid.getCell(new Position(0, 1)).hasEnergyPellet());
        assertEquals(100 - GameParameters.MOVE_COST
                        + GameParameters.ENERGY_PELLET_VALUE, alice.getEnergy());
    }

    // ---- Dégâts, bouclier, mort ----

    @Test
    void shieldAbsorbsOneHitThenDisables() {
        alice.setShieldActive(true);
        assertTrue(alice.takeDamage(50));
        assertEquals(100, alice.getEnergy());
        assertFalse(alice.isShieldActive());
        assertFalse(alice.takeDamage(50));
        assertEquals(50, alice.getEnergy());
    }

    @Test
    void combatantDiesWhenEnergyReachesZero() {
        assertTrue(alice.isAlive());
        alice.loseEnergy(100);
        assertFalse(alice.isAlive());
        assertEquals(1, model.getAliveCombatants().size());
    }

    // ---- Armes ----

    @Test
    void horizontalShotHitsFirstEnemyOnSameLine() {
        bob.setPosition(new Position(0, 3));
        HorizontalShot shot = new HorizontalShot(GameParameters.SHOT_DAMAGE, 4);
        List<Combatant> hit = shot.use(alice, model, new Position(0, 7));
        assertEquals(1, hit.size());
        assertSame(bob, hit.get(0));
        assertEquals(100 - GameParameters.SHOT_DAMAGE, bob.getEnergy());
    }

    @Test
    void horizontalShotStoppedByWall() {
        bob.setPosition(new Position(0, 3));
        grid.getCell(new Position(0, 2)).setWall(true);
        HorizontalShot shot = new HorizontalShot(GameParameters.SHOT_DAMAGE, 4);
        assertTrue(shot.use(alice, model, new Position(0, 7)).isEmpty());
    }

    @Test
    void verticalShotHitsTargetOnSameColumn() {
        bob.setPosition(new Position(3, 0));
        VerticalShot shot = new VerticalShot(GameParameters.SHOT_DAMAGE, 4);
        List<Combatant> hit = shot.use(alice, model, new Position(7, 0));
        assertEquals(1, hit.size());
        assertSame(bob, hit.get(0));
    }

    @Test
    void mineExplodesWhenCombatantStepsOnIt() {
        grid.getCell(new Position(0, 1)).setWeaponOnGround(
                new Mine(GameParameters.MINE_DAMAGE, false));
        model.move(alice, new Position(0, 1));
        assertEquals(100 - GameParameters.MOVE_COST
                        - GameParameters.MINE_DAMAGE, alice.getEnergy());
        assertNull(grid.getCell(new Position(0, 1)).getWeaponOnGround());
    }

    @Test
    void bombExplodesAfterCountdownAndHitsNeighbors() {
        Bomb bomb = new Bomb(GameParameters.BOMB_DAMAGE, 1, true);
        grid.getCell(new Position(0, 1)).setWeaponOnGround(bomb);
        bob.setPosition(new Position(1, 1)); // voisin 8
        model.endOfTurn();                   // countdown 1 -> 0, explose
        assertEquals(100 - GameParameters.BOMB_DAMAGE, bob.getEnergy());
        assertNull(grid.getCell(new Position(0, 1)).getWeaponOnGround());
    }

    // ---- Patterns ----

    @Test
    void proxyHidesHiddenWeaponFromNonOwner() {
        Mine mine = new Mine(GameParameters.MINE_DAMAGE, false);
        mine.setOwner(alice);
        grid.getCell(new Position(2, 2)).setWeaponOnGround(mine);
        GameModelProxy bobProxy = new GameModelProxy(model, bob);
        assertSame(mine, aliceProxy.getVisibleWeaponAt(new Position(2, 2)));
        assertNull(bobProxy.getVisibleWeaponAt(new Position(2, 2)));
    }

    @Test
    void proxyPreventsActingOnAnotherCombatant() {
        assertFalse(aliceProxy.move(bob, new Position(6, 6)));
        assertEquals(new Position(7, 7), bob.getPosition());
    }

    @Test
    void factoryProducesCombatantWithDefaultLoadout() {
        Combatant c = new StandardCombatantFactory().create("Hero", new Position(0, 0));
        assertEquals(GameParameters.INITIAL_ENERGY, c.getEnergy());
        long shots = c.getWeapons().stream().filter(w -> w instanceof HorizontalShot).count();
        long bombs = c.getWeapons().stream().filter(w -> w instanceof Bomb).count();
        assertEquals(GameParameters.DEFAULT_SHOT_COUNT, shots);
        assertEquals(GameParameters.DEFAULT_BOMB_COUNT, bombs);
    }

    @Test
    void aggressiveStrategyShootsWhenAligned() {
        alice.addWeapon(new HorizontalShot(GameParameters.SHOT_DAMAGE, 4));
        bob.setPosition(new Position(0, 3));
        Action a = new AggressiveStrategy().decideAction(alice, aliceProxy);
        assertEquals(Action.Type.SHOOT_H, a.type());
    }
}