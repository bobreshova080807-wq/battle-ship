package com.university.battleship.service;

import com.university.battleship.event.GameEvent;
import com.university.battleship.event.ShotEvent;
import com.university.battleship.model.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GameServiceTest {

    private GameService createService() {
        return new GameService(new Random(42));
    }

    @Test
    void applyShot_missOnWater() {
        GameService service = createService();
        Fleet fleet = new Fleet(List.of(), List.of());
        Player shooter = new Player("A", fleet, new Board(fleet), new Knowledge());
        Player victim = new Player("B", fleet, new Board(fleet), new Knowledge());

        List<GameEvent> events = service.applyShot(shooter, victim, new Coordinate(0, 0));

        assertEquals(CellState.MISS, victim.board().getState(new Coordinate(0, 0)));
        assertTrue(shooter.knowledge().isShot(new Coordinate(0, 0)));
    }

    @Test
    void applyShot_hitOnShip() {
        GameService service = createService();
        Ship ship = new Ship(ShipType.DESTROYER,
                List.of(new Coordinate(2, 2), new Coordinate(2, 3)));
        Fleet victimFleet = new Fleet(List.of(ship), List.of());
        Fleet shooterFleet = new Fleet(List.of(), List.of());

        Player shooter = new Player("A", shooterFleet, new Board(shooterFleet), new Knowledge());
        Player victim = new Player("B", victimFleet, new Board(victimFleet), new Knowledge());

        List<GameEvent> events = service.applyShot(shooter, victim, new Coordinate(2, 2));

        assertEquals(CellState.HIT, victim.board().getState(new Coordinate(2, 2)));
        assertFalse(ship.isSunk());
    }

    @Test
    void applyShot_sunkShip() {
        GameService service = createService();
        Ship ship = new Ship(ShipType.SUBMARINE, List.of(new Coordinate(5, 5)));
        Fleet victimFleet = new Fleet(List.of(ship), List.of());
        Fleet shooterFleet = new Fleet(List.of(), List.of());

        Player shooter = new Player("A", shooterFleet, new Board(shooterFleet), new Knowledge());
        Player victim = new Player("B", victimFleet, new Board(victimFleet), new Knowledge());

        List<GameEvent> events = service.applyShot(shooter, victim, new Coordinate(5, 5));

        assertTrue(ship.isSunk());
        assertEquals(CellState.SUNK, victim.board().getState(new Coordinate(5, 5)));
    }

    @Test
    void applyShot_alreadyShot_returnsEvent() {
        GameService service = createService();
        Fleet fleet = new Fleet(List.of(), List.of());
        Player shooter = new Player("A", fleet, new Board(fleet), new Knowledge());
        Player victim = new Player("B", fleet, new Board(fleet), new Knowledge());

        service.applyShot(shooter, victim, new Coordinate(0, 0));
        List<GameEvent> events = service.applyShot(shooter, victim, new Coordinate(0, 0));

        ShotEvent lastEvent = (ShotEvent) events.get(events.size() - 1);
        assertEquals(ShotResult.ALREADY_SHOT, lastEvent.shotResult());
    }

    @Test
    void checkWinner_returnsNullWhenNoWinner() {
        GameService service = createService();
        Ship ship = new Ship(ShipType.SUBMARINE, List.of(new Coordinate(0, 0)));
        Fleet fleet = new Fleet(List.of(ship), List.of());
        Player p1 = new Player("A", fleet, new Board(fleet), new Knowledge());
        Player p2 = new Player("B", fleet, new Board(fleet), new Knowledge());

        assertNull(service.checkWinner(p1, p2));
    }

    @Test
    void checkWinner_returnsWinnerWhenOpponentDefeated() {
        GameService service = createService();
        Ship ship1 = new Ship(ShipType.SUBMARINE, List.of(new Coordinate(0, 0)));
        Ship ship2 = new Ship(ShipType.SUBMARINE, List.of(new Coordinate(1, 1)));
        ship2.hit(new Coordinate(1, 1));

        Fleet fleet1 = new Fleet(List.of(ship1), List.of());
        Fleet fleet2 = new Fleet(List.of(ship2), List.of());
        Player p1 = new Player("A", fleet1, new Board(fleet1), new Knowledge());
        Player p2 = new Player("B", fleet2, new Board(fleet2), new Knowledge());

        assertEquals("A", service.checkWinner(p1, p2));
    }
}