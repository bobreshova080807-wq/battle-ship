package com.university.battleship.strategy;

import com.university.battleship.model.Coordinate;
import com.university.battleship.model.Knowledge;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Стратегия случайной стрельбы.
 *
 * <p>Выбирает случайную необстрелянную клетку.
 * Наименее эффективная стратегия: требует много выстрелов для поиска кораблей.
 *
 */
public final class RandomStrategy implements ShotStrategy {
    private final Random random;

    /**
     * Создаёт стратегию с заданным генератором случайных чисел.
     *
     * @param random генератор случайных чисел
     */
    public RandomStrategy(Random random) {
        this.random = random;
    }

    /**
     * Выбирает случайную необстрелянную клетку.
     *
     * <p>Метод перебирает все клетки поля 10×10, собирает необстрелянные
     * в список и выбирает одну случайную. Если свободных клеток нет —
     * выбрасывает {@link IllegalStateException}.
     *
     * @param knowledge карта знаний игрока о поле противника
     * @return координата случайной необстрелянной клетки
     * @throws IllegalStateException если все клетки уже обстреляны
     */
    @Override
    public Coordinate chooseShot(Knowledge knowledge) {
        List<Coordinate> free = new ArrayList<>();

        for (int row = 0; row < Coordinate.BOARD_SIZE; row++) {
            for (int col = 0; col < Coordinate.BOARD_SIZE; col++) {
                Coordinate coord = new Coordinate(row, col);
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
        return "Случайная";
    }
}