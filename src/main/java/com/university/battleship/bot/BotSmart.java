package com.university.battleship.bot;

import com.university.battleship.model.Coordinate;
import com.university.battleship.model.Knowledge;
import com.university.battleship.strategy.SmartStrategy;

import java.util.Random;

/**
 * Умный бот со стратегией добивания.
 *
 * <p>Добивает раненые корабли, иначе стреляет случайно.
 * Наиболее эффективный бот из базовых стратегий.
 */
public final class BotSmart implements Bot {
    private final SmartStrategy strategy;

    /**
     * Создаёт бота с заданным генератором случайных чисел.
     *
     * @param random генератор случайных чисел
     */
    public BotSmart(Random random){
        this.strategy = new SmartStrategy(random);
    }

    @Override
    public Coordinate chooseShot(Knowledge knowledge){
        return strategy.chooseShot(knowledge);
    }

    @Override
    public String getName(){
        return strategy.getName();
    }

    @Override
    public String getBotName(){
        return "Умный бот.";
    }

    @Override
    public String getDescription(){
        return "Бот добивает задетые корабли, иначе стреляет случайно по еще необстрелянным клеткам.";
    }
}
