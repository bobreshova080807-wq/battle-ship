package com.university.battleship.demo;

import com.university.battleship.bot.BotRandom;
import com.university.battleship.bot.BotSmart;
import com.university.battleship.strategy.ShotStrategy;
import com.university.battleship.tournament.Tournament;
import com.university.battleship.tournament.TournamentParallel;
import com.university.battleship.tournament.TournamentStatistics;

import java.util.Random;
import java.util.function.Function;

/**
 * Точка входа для демонстрации турнира (второй этап проекта).
 *
 * <p>Запускает последовательный и параллельный прогон партий между
 * ботами с разными стратегиями (случайной и умной). Выводит итоговую
 * статистику побед и время выполнения каждого режима.
 *
 * <p>Использует фиксированные зерна генератора случайных чисел для
 * обеспечения полной воспроизводимости результатов турнира.
 */
public class TournamentDemo {

    /**
     * Запускает демонстрацию турнира.
     *
     * <p>Последовательность действий:
     * <ol>
     *   <li>Создаёт экземпляры ботов (случайный и умный) с заданными зернами.</li>
     *   <li>Проводит последовательный турнир на 10 партий и выводит статистику.</li>
     *   <li>Проводит параллельный турнир на 100 партий в 4 потока и выводит статистику.</li>
     * </ol>
     *
     */
    public static void main(String[] args) {
        System.out.println("**** МОРСКОЙ БОЙ ТУРНИР (ДЕМО) ****");

        Function<Random, ShotStrategy> randomBotFactory = (Random random) -> new BotRandom(random);
        Function<Random, ShotStrategy> smartBotFactory = (Random random) -> new BotSmart(random);

        System.out.println("Участники турнира:");
        System.out.println("  1. Случайный бот — стреляет случайно");
        System.out.println("  2. Умный бот — добивает раненые корабли");
        System.out.println();

        System.out.println("Проводим последовательный турнир на 10 партий...\n");
        long startTime = System.currentTimeMillis();

        Tournament tournament = new Tournament(10, 3, 42);
        BotRandom randomBot = new BotRandom(new Random(42));
        BotSmart smartBot = new BotSmart(new Random(43));
        TournamentStatistics stats = tournament.run(randomBot, smartBot);

        long endTime = System.currentTimeMillis();
        System.out.println("Время выполнения: " + (endTime - startTime) + " мс\n");
        stats.print();

        System.out.println("\nПроводим параллельный турнир на 100 партий (4 потока)...\n");
        startTime = System.currentTimeMillis();

        TournamentParallel parallelTournament = new TournamentParallel(100, 3, 42, 4);
        TournamentStatistics parallelStats = parallelTournament.run(
                randomBotFactory,
                smartBotFactory
        );

        endTime = System.currentTimeMillis();
        System.out.println("Время выполнения: " + (endTime - startTime) + " мс\n");
        parallelStats.print();
    }
}