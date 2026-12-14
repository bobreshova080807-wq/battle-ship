package com.university.battleship.demo;

import com.university.battleship.game.ConsoleGame;

import java.util.Random;

/**
 * Точка входа для консольной игры "Морской бой".
 *
 * <p>Один генератор {@link Random} с фиксированным зерном используется
 * для игры, генерации флота и бота — это обеспечивает воспроизводимость.
 */
public final class ConsoleGameDemo {

    public static void main(String[] args) {
        System.out.println("**** МОРСКОЙ БОЙ (КОНСОЛЬНАЯ ВЕРСИЯ) ****");
        System.out.println();

        // Один генератор на всю игру — для воспроизводимости
        Random random = new Random(42);

        ConsoleGame game = new ConsoleGame(random);
        game.play();
    }
}