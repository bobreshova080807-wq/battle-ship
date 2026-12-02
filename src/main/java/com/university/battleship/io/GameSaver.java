package com.university.battleship.io;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.university.battleship.model.Player;

import java.io.File;
import java.io.IOException;

/**
 * Сохранение состояния игры в JSON.
 *
 * <p>Использует библиотеку Jackson для сериализации.
 * Сохраняет полное состояние партии для последующего восстановления.
 *
 * <p>Пример использования:
 * <pre>{@code
 * GameSaver saver = new GameSaver();
 * saver.save(player1, player2, 42, 10, new File("game.json"));
 * }</pre>
 */
public final class GameSaver {

    private final ObjectMapper mapper;

    /**
     * Создаёт сериализатор с настройками форматирования.
     */
    public GameSaver(){
        this.mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    /**
     * Сохраняет состояние игры в файл.
     *
     * @param player1    первый игрок
     * @param player2    второй игрок
     * @param randomSeed зерно генератора случайных чисел
     * @param countShots количество выстрелов
     * @param file       файл для сохранения
     * @throws IOException если произошла ошибка записи
     */
    public void save(Player player1, Player player2,
                     long randomSeed, int countShots, File file) throws IOException{
        GameState gameState = GameState.fromGame(player1, player2, randomSeed, countShots);
        mapper.writeValue(file, gameState);
    }

    /**
     * Сохраняет состояние игры в строку JSON.
     *
     * @param player1    первый игрок
     * @param player2    второй игрок
     * @param randomSeed зерно генератора случайных чисел
     * @param countShots количество выстрелов
     * @return JSON-строка с состоянием игры
     * @throws IOException если произошла ошибка сериализации
     */
    public String saveToString(Player player1, Player player2,
                               long randomSeed, int countShots) throws IOException{
        GameState gameState = GameState.fromGame(player1, player2, randomSeed, countShots);
        return mapper.writeValueAsString(gameState);
    }
}
