package com.university.battleship.bot;

import com.university.battleship.model.Coordinate;
import com.university.battleship.model.Knowledge;
import com.university.battleship.strategy.RandomStrategy;

import java.util.Random;

public final class BotRandom implements Bot {
    private final RandomStrategy strategy;

    public BotRandom(Random random){
        this.strategy = new RandomStrategy(random);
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
        return "Случайный бот.";
    }

    @Override
    public String getDescription(){
        return "Бот стреляет случайно по еще необстрелянным клеткам.";
    }

}
