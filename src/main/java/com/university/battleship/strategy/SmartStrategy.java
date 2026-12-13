package com.university.battleship.strategy;

import com.university.battleship.model.CellState;
import com.university.battleship.model.Coordinate;
import com.university.battleship.model.Knowledge;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Умная стратегия: добивает раненые корабли, иначе стреляет случайно.
 *
 * <p>Если есть клетки с попаданием ({@link CellState#HIT}), стреляет по
 * соседним необстрелянным клеткам. Иначе выбирает случайную необстрелянную
 * клетку.
 *
 * <p>Наиболее эффективная стратегия: минимизирует количество выстрелов.
 *
 */
public final class SmartStrategy implements ShotStrategy {
    private final Random random;

    /**
     * Создаёт стратегию с заданным генератором случайных чисел.
     *
     * @param random генератор случайных чисел
     */
    public SmartStrategy(Random random) {
        this.random = random;
    }

    /**
     * Выбирает координату для выстрела.
     *
     * <p>Алгоритм:
     * <ol>
     *   <li>Ищет все клетки с состоянием {@link CellState#HIT} (раненые корабли)</li>
     *   <li>Собирает их необстрелянных соседей в список {@code targets}</li>
     *   <li>Если {@code targets} не пуст — выбирает случайную клетку из него
     *       (добивание раненого корабля)</li>
     *   <li>Иначе — выбирает случайную необстрелянную клетку поля</li>
     * </ol>
     *
     * <p>Если все клетки уже обстреляны, выбрасывает
     * {@link IllegalStateException}.
     *
     * @param knowledge карта знаний игрока о поле противника
     * @return координата для выстрела
     * @throws IllegalStateException если все клетки уже обстреляны
     */
    @Override
    public Coordinate chooseShot(Knowledge knowledge) {
        List<Coordinate> targets = new ArrayList<>();

        for (int r = 0; r < Coordinate.BOARD_SIZE; r++) {
            for (int c = 0; c < Coordinate.BOARD_SIZE; c++) {
                Coordinate coord = new Coordinate(r, c);
                if (knowledge.getState(coord) == CellState.HIT) {
                    targets.addAll(coord.neighbors().stream()
                            .filter(n -> !knowledge.isShot(n))
                            .toList());
                }
            }
        }

        if (!targets.isEmpty()) {
            return targets.get(random.nextInt(targets.size()));
        }

        List<Coordinate> free = new ArrayList<>();
        for (int r = 0; r < Coordinate.BOARD_SIZE; r++) {
            for (int c = 0; c < Coordinate.BOARD_SIZE; c++) {
                Coordinate coord = new Coordinate(r, c);
                if (!knowledge.isShot(coord)) {
                    free.add(coord);
                }
            }
        }
        if (free.isEmpty()) {
            throw new IllegalStateException(
                    "Нет свободных клеток для выстрела. " +
                            "Возможно, checkWinner не определил победителя вовремя."
            );
        }
        return free.get(random.nextInt(free.size()));
    }

    @Override
    public String getName() {
        return "Умная";
    }
}