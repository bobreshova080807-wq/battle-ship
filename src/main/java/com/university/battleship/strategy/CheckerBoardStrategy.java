package com.university.battleship.strategy;

import com.university.battleship.model.Coordinate;
import com.university.battleship.model.Knowledge;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Стратегия стрельбы в шахматном порядке.
 *
 * <p>Сначала обстреливает клетки, где {@code (row + col) чётное},
 * затем — где {@code (row + col) нечётное}. Эффективнее случайной:
 * теоретически достаточно 50 выстрелов для поиска всех кораблей
 * (поскольку каждый корабль занимает хотя бы 2 клетки, он обязательно
 * попадает на клетку одной из фаз).
 *
 */
public final class CheckerBoardStrategy implements ShotStrategy {
    private final Random random;

    /**
     * Создаёт стратегию с заданным генератором случайных чисел.
     *
     * @param random генератор случайных чисел
     */
    public CheckerBoardStrategy(Random random) {
        this.random = random;
    }

    /**
     * Выбирает координату для выстрела в шахматном порядке.
     *
     * <p>Алгоритм:
     * <ol>
     *   <li>Собирает все свободные клетки с {@code (row + col) % 2 == 0}
     *       (чётная фаза)</li>
     *   <li>Если такие есть — выбирает одну случайную</li>
     *   <li>Иначе — собирает все свободные клетки с {@code (row + col) % 2 == 1}
     *       (нечётная фаза) и выбирает одну случайную</li>
     *   <li>Если свободных клеток нет вообще — выбрасывает
     *       {@link IllegalStateException}</li>
     * </ol>
     *
     * <p>Такой порядок гарантирует, что стратегия сначала "пройдёт" по
     * половине поля, а затем — по второй половине, что эффективно
     * для поиска кораблей длиной ≥ 2 клеток.
     *
     * @param knowledge карта знаний игрока о поле противника
     * @return координата для выстрела
     * @throws IllegalStateException если все клетки уже обстреляны
     */
    @Override
    public Coordinate chooseShot(Knowledge knowledge) {
        // чётные клетки
        List<Coordinate> evenFree = new ArrayList<>();

        for (int r = 0; r < Coordinate.BOARD_SIZE; r++) {
            for (int c = 0; c < Coordinate.BOARD_SIZE; c++) {
                if ((r + c) % 2 == 0) {
                    Coordinate coord = new Coordinate(r, c);
                    if (!knowledge.isShot(coord)) {
                        evenFree.add(coord);
                    }
                }
            }
        }

        if (!evenFree.isEmpty()) {
            return evenFree.get(random.nextInt(evenFree.size()));
        }

        // нечётные клетки
        List<Coordinate> oddFree = new ArrayList<>();

        for (int r = 0; r < Coordinate.BOARD_SIZE; r++) {
            for (int c = 0; c < Coordinate.BOARD_SIZE; c++) {
                if ((r + c) % 2 == 1) {
                    Coordinate coord = new Coordinate(r, c);
                    if (!knowledge.isShot(coord)) {
                        oddFree.add(coord);
                    }
                }
            }
        }

        if (!oddFree.isEmpty()) {
            return oddFree.get(random.nextInt(oddFree.size()));
        }

        throw new IllegalStateException(
                "Нет свободных клеток для выстрела. " +
                        "Возможно, checkWinner не определил победителя вовремя."
        );
    }

    @Override
    public String getName() {
        return "Шахматная";
    }
}