package com.university.battleship.bot;

import com.university.battleship.strategy.ShotStrategy;

public interface Bot extends ShotStrategy {

    String getBotName();

    String getDescription();
}
