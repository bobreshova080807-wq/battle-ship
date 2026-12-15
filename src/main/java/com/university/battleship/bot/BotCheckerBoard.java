package com.university.battleship.bot;

import com.university.battleship.model.Coordinate;
import com.university.battleship.model.Knowledge;
import com.university.battleship.strategy.CheckerBoardStrategy;

import java.util.Random;

/**
 * Бот со шахматной стратегией.
 *
 * <p>Сначала обстреливает клетки, где (row+col) чётное, затем нечётное.
 * Эффективнее случайного: теоретически достаточно 50 выстрелов для
 * обнаружения всех кораблей.
 */
public final class BotCheckerBoard implements Bot {
    private final CheckerBoardStrategy strategy;

    /**
     * Создаёт бота с заданным генератором случайных чисел.
     *
     * @param random генератор случайных чисел
     */
    public BotCheckerBoard(Random random) {
        this.strategy = new CheckerBoardStrategy(random);
    }

    @Override
    public Coordinate chooseShot(Knowledge knowledge) {
        return strategy.chooseShot(knowledge);
    }

    @Override
    public String getName() {
        return strategy.getName();
    }

    @Override
    public String getBotName() {
        return "Шахматный бот.";
    }

    @Override
    public String getDescription() {
        return "Бот стреляет в шахматном порядке: сначала чётные клетки, затем нечётные.";
    }
}