package com.university.battleship.save;

import com.university.battleship.model.*;
import com.university.battleship.service.FleetGenerator;
import com.university.battleship.service.GameService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты сохранения и загрузки состояния игры.
 *
 * <p>Проверяют выполнение требования ТЗ:
 * «Состояние партии сохраняется в JSON и восстанавливается без потерь;
 * повтор партии из журнала даёт ту же позицию».
 */
class GameSnapshotTest {

    /**
     * Проверяет, что сохранение и загрузка восстанавливают состояние
     * полей, знаний, кораблей и мин без потерь.
     */
    @Test
    void saveAndLoad_preservesState(@TempDir Path tempDir) throws Exception {
        Random random = new Random(42);
        GameService service = new GameService(random);
        FleetGenerator gen = new FleetGenerator(random);

        Fleet f1 = gen.generate(3);
        Fleet f2 = gen.generate(3);
        Player p1 = new Player("Игрок", f1, new Board(f1), new Knowledge());
        Player p2 = new Player("Бот", f2, new Board(f2), new Knowledge());

        Coordinate shot1 = new Coordinate(0, 0);
        service.applyShot(p1, p2, shot1);
        Coordinate shot2 = new Coordinate(5, 5);
        service.applyShot(p2, p1, shot2);

        GameSnapshot snapshot = GameSnapshot.fromGame(42, 3, "Игрок", p1, p2);
        Path file = tempDir.resolve("test.json");
        snapshot.save(file);

        GameSnapshot loaded = GameSnapshot.load(file);

        assertEquals(42, loaded.getSeed());
        assertEquals(3, loaded.getRound());
        assertEquals("Игрок", loaded.getCurrentPlayer());

        Player[] restored = loaded.toPlayers();
        Player r1 = restored[0];
        Player r2 = restored[1];

        for (int r = 0; r < Coordinate.BOARD_SIZE; r++) {
            for (int c = 0; c < Coordinate.BOARD_SIZE; c++) {
                Coordinate coord = new Coordinate(r, c);
                assertEquals(p1.board().getState(coord), r1.board().getState(coord),
                        "Board mismatch at " + coord);
                assertEquals(p2.board().getState(coord), r2.board().getState(coord),
                        "Bot board mismatch at " + coord);
            }
        }

        for (int r = 0; r < Coordinate.BOARD_SIZE; r++) {
            for (int c = 0; c < Coordinate.BOARD_SIZE; c++) {
                Coordinate coord = new Coordinate(r, c);
                assertEquals(p1.knowledge().getState(coord), r1.knowledge().getState(coord),
                        "Knowledge mismatch at " + coord);
            }
        }

        assertEquals(p1.fleet().getShips().size(), r1.fleet().getShips().size());
        assertEquals(p1.fleet().getMines().size(), r1.fleet().getMines().size());
    }

    /**
     * Проверяет, что продолжение игры после загрузки даёт ту же позицию,
     * что и непрерывная игра.
     *
     * <p>Это ключевой тест на выполнение требования ТЗ о воспроизводимости
     * из журнала.
     */
    @Test
    void restoredGame_continuesCorrectly(@TempDir Path tempDir) throws Exception {
        Random random = new Random(42);
        GameService service = new GameService(random);
        FleetGenerator gen = new FleetGenerator(random);

        Fleet f1 = gen.generate(3);
        Fleet f2 = gen.generate(3);
        Player p1 = new Player("Игрок", f1, new Board(f1), new Knowledge());
        Player p2 = new Player("Бот", f2, new Board(f2), new Knowledge());

        service.applyShot(p1, p2, new Coordinate(0, 0));

        GameSnapshot snapshot = GameSnapshot.fromGame(42, 1, "Бот", p1, p2);
        Path file = tempDir.resolve("mid.json");
        snapshot.save(file);

        service.applyShot(p2, p1, new Coordinate(1, 1));
        service.applyShot(p1, p2, new Coordinate(2, 2));
        int originalAliveShips = p2.fleet().getAliveShipsCount();

        GameSnapshot loaded = GameSnapshot.load(file);
        Player[] restored = loaded.toPlayers();
        GameService service2 = new GameService(new Random(42));

        service2.applyShot(restored[1], restored[0], new Coordinate(1, 1));
        service2.applyShot(restored[0], restored[1], new Coordinate(2, 2));
        int restoredAliveShips = restored[1].fleet().getAliveShipsCount();

        assertEquals(originalAliveShips, restoredAliveShips,
                "После загрузки игра должна продолжаться идентично");
    }

    /**
     * Проверяет, что загрузка пустого сохранения (без кораблей) работает.
     */
    @Test
    void saveAndLoad_emptyFleet(@TempDir Path tempDir) throws Exception {
        Fleet emptyFleet = new Fleet(List.of(), List.of());
        Player p1 = new Player("Игрок", emptyFleet, new Board(emptyFleet), new Knowledge());
        Player p2 = new Player("Бот", emptyFleet, new Board(emptyFleet), new Knowledge());

        GameSnapshot snapshot = GameSnapshot.fromGame(42, 0, "Игрок", p1, p2);
        Path file = tempDir.resolve("empty.json");
        snapshot.save(file);

        GameSnapshot loaded = GameSnapshot.load(file);
        Player[] restored = loaded.toPlayers();

        assertEquals(0, restored[0].fleet().getShips().size());
        assertEquals(0, restored[1].fleet().getShips().size());
    }

    /**
     * Проверяет, что взорванные мины сохраняются и восстанавливаются.
     */
    @Test
    void saveAndLoad_explodedMines(@TempDir Path tempDir) throws Exception {
        Random random = new Random(42);
        GameService service = new GameService(random);
        FleetGenerator gen = new FleetGenerator(random);

        Fleet f1 = gen.generate(3);
        Fleet f2 = gen.generate(3);
        Player p1 = new Player("Игрок", f1, new Board(f1), new Knowledge());
        Player p2 = new Player("Бот", f2, new Board(f2), new Knowledge());

        Mine botMine = p2.fleet().getMines().get(0);
        service.applyShot(p1, p2, botMine.getCoord());

        int activeMinesBefore = p2.fleet().getActiveMinesCount();

        GameSnapshot snapshot = GameSnapshot.fromGame(42, 1, "Бот", p1, p2);
        Path file = tempDir.resolve("mine.json");
        snapshot.save(file);

        GameSnapshot loaded = GameSnapshot.load(file);
        Player[] restored = loaded.toPlayers();

        assertEquals(activeMinesBefore, restored[1].fleet().getActiveMinesCount(),
                "Количество активных мин должно совпадать после загрузки");
    }
}
