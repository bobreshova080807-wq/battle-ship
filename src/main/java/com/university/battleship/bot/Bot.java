package com.university.battleship.bot;

import com.university.battleship.strategy.ShotStrategy;

/**
 * Бот для автоматической игры.
 *
 * <p>Бот — это игрок, который использует стратегию для выбора выстрелов.
 * Расширяет {@link ShotStrategy} дополнительными методами для получения
 * имени и описания бота.
 */
public interface Bot extends ShotStrategy {

    /**
     * Возвращает имя бота.
     *
     * @return имя бота
     */
    String getBotName();

    /**
     * Возвращает описание стратегии бота.
     *
     * @return описание
     */
    String getDescription();
}
