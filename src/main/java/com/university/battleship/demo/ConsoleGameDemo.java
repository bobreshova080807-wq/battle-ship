package com.university.battleship.demo;

import com.university.battleship.bot.BotRandom;
import com.university.battleship.game.ConsoleGame;

import java.util.Random;

/**
 * Точка входа для консольной игры "Морской бой".
 */
public final class ConsoleGameDemo {

    public static void main(String[] args) {
        System.out.println("**** МОРСКОЙ БОЙ (КОНСОЛЬНАЯ ВЕРСИЯ) ****");
        System.out.println();

        Random random = new Random(42);
        BotRandom bot = new BotRandom(random);

        ConsoleGame game = new ConsoleGame(42, bot);
        game.play();
    }
}