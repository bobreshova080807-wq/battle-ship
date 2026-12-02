package com.university.battleship.io;

import com.university.battleship.model.*;
import com.university.battleship.service.FleetGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты сохранения и загрузки состояния игры.
 */
class GameSaverLoaderTest {

    @Test
    void saveAndLoad_preservesGameState(@TempDir Path tempDir) throws IOException {
        Random random = new Random(42);
        FleetGenerator generator = new FleetGenerator(random);

        Fleet fleet1 = generator.generate(3);
        Fleet fleet2 = generator.generate(3);

        Player player1 = new Player("Игрок1", fleet1, new Board(fleet1), new Knowledge());
        Player player2 = new Player("Игрок2", fleet2, new Board(fleet2), new Knowledge());

        GameSaver saver = new GameSaver();
        File file = tempDir.resolve("game.json").toFile();
        saver.save(player1, player2, 42, 10, file);

        GameLoader loader = new GameLoader();
        GameState state = loader.load(file);

        assertEquals("Игрок1", state.player1Name());
        assertEquals("Игрок2", state.player2Name());
        assertEquals(42, state.randomSeed());
        assertEquals(10, state.countShots());
    }

    @Test
    void restorePlayers_createsValidPlayers() throws IOException {
        Random random = new Random(42);
        FleetGenerator generator = new FleetGenerator(random);

        Fleet fleet1 = generator.generate(3);
        Fleet fleet2 = generator.generate(3);

        Player player1 = new Player("Игрок1", fleet1, new Board(fleet1), new Knowledge());
        Player player2 = new Player("Игрок2", fleet2, new Board(fleet2), new Knowledge());

        GameState state = GameState.fromGame(player1, player2, 42, 5);

        GameLoader loader = new GameLoader();
        Player[] restored = loader.restorePlayers(state);

        assertEquals("Игрок1", restored[0].name());
        assertEquals("Игрок2", restored[1].name());
        assertEquals(fleet1.getShips().size(), restored[0].fleet().getShips().size());
        assertEquals(fleet2.getShips().size(), restored[1].fleet().getShips().size());
    }

    @Test
    void saveAndLoad_preservesSunkShips() throws IOException {
        Ship ship = new Ship(ShipType.DESTROYER,
                List.of(new Coordinate(5, 5), new Coordinate(5, 6)));
        ship.hit(new Coordinate(5, 5));
        ship.hit(new Coordinate(5, 6));

        Fleet fleet = new Fleet(List.of(ship), List.of());
        Player player = new Player("Test", fleet, new Board(fleet), new Knowledge());
        Player opponent = new Player("Opp",
                new Fleet(List.of(new Ship(ShipType.BOAT, List.of(new Coordinate(0, 0)))), List.of()),
                new Board(new Fleet(List.of(new Ship(ShipType.BOAT, List.of(new Coordinate(0, 0)))), List.of())),
                new Knowledge());

        GameState state = GameState.fromGame(player, opponent, 42, 0);

        GameLoader loader = new GameLoader();
        Player[] restored = loader.restorePlayers(state);

        assertTrue(restored[0].fleet().getShips().get(0).isSunk());
    }

    @Test
    void saveAndLoad_preservesRevealedMines() throws IOException {
        Mine mine = new Mine(new Coordinate(3, 3));
        Fleet fleet = new Fleet(List.of(), List.of(mine));

        fleet.revealMine(new Coordinate(3, 3));

        assertTrue(fleet.isMineRevealed(new Coordinate(3, 3)),
                "Мина должна быть помечена как выданная до сохранения");

        Player player = new Player("Test", fleet, new Board(fleet), new Knowledge());
        Player opponent = new Player("Opp",
                new Fleet(List.of(new Ship(ShipType.BOAT, List.of(new Coordinate(0, 0)))), List.of()),
                new Board(new Fleet(List.of(new Ship(ShipType.BOAT, List.of(new Coordinate(0, 0)))), List.of())),
                new Knowledge());

        GameState state = GameState.fromGame(player, opponent, 42, 0);

        GameLoader loader = new GameLoader();
        Player[] restored = loader.restorePlayers(state);

        assertTrue(restored[0].fleet().isMineRevealed(new Coordinate(3, 3)),
                "Мина должна быть помечена как выданная после восстановления");
    }
}