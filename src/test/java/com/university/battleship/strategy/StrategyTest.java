package com.university.battleship.strategy;

import com.university.battleship.model.CellState;
import com.university.battleship.model.Coordinate;
import com.university.battleship.model.Knowledge;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class StrategyTest {

    @Test
    void randomStrategy_choosesUnshotCell() {
        RandomStrategy strategy = new RandomStrategy(new Random(42));
        Knowledge knowledge = new Knowledge();

        // Обстреляем половину поля
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 10; c++) {
                knowledge.update(new Coordinate(r, c), CellState.MISS);
            }
        }

        Coordinate shot = strategy.chooseShot(knowledge);
        assertFalse(knowledge.isShot(shot));
    }

    @Test
    void randomStrategy_noFreeCells_throwsException() {
        RandomStrategy strategy = new RandomStrategy(new Random(42));
        Knowledge knowledge = new Knowledge();

        // Обстреляем всё поле
        for (int r = 0; r < 10; r++) {
            for (int c = 0; c < 10; c++) {
                knowledge.update(new Coordinate(r, c), CellState.MISS);
            }
        }

        assertThrows(IllegalStateException.class, () -> strategy.chooseShot(knowledge));
    }

    @Test
    void smartStrategy_targetsHitCellNeighbors() {
        SmartStrategy strategy = new SmartStrategy(new Random(42));
        Knowledge knowledge = new Knowledge();

        // Помечаем клетку как HIT
        knowledge.update(new Coordinate(5, 5), CellState.HIT);

        Coordinate shot = strategy.chooseShot(knowledge);
        // Выстрел должен быть рядом с (5,5)
        assertTrue(Math.abs(shot.row() - 5) + Math.abs(shot.col() - 5) == 1);
    }

    @Test
    void smartStrategy_noHits_choosesRandomUnshot() {
        SmartStrategy strategy = new SmartStrategy(new Random(42));
        Knowledge knowledge = new Knowledge();

        Coordinate shot = strategy.chooseShot(knowledge);
        assertFalse(knowledge.isShot(shot));
    }

    @Test
    void checkerBoardStrategy_choosesUnshotCell() {
        CheckerBoardStrategy strategy = new CheckerBoardStrategy(new Random(42));
        Knowledge knowledge = new Knowledge();

        Coordinate shot = strategy.chooseShot(knowledge);
        assertFalse(knowledge.isShot(shot));
    }

    @Test
    void checkerBoardStrategy_noFreeCells_throwsException() {
        CheckerBoardStrategy strategy = new CheckerBoardStrategy(new Random(42));
        Knowledge knowledge = new Knowledge();

        for (int r = 0; r < 10; r++) {
            for (int c = 0; c < 10; c++) {
                knowledge.update(new Coordinate(r, c), CellState.MISS);
            }
        }

        assertThrows(IllegalStateException.class, () -> strategy.chooseShot(knowledge));
    }
}