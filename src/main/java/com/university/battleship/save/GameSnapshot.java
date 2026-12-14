package com.university.battleship.save;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.university.battleship.model.*;
import com.university.battleship.service.FleetGenerator;
import com.university.battleship.service.GameService;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Моментальный снимок состояния партии для сохранения в JSON.
 *
 * <p>Содержит всё необходимое для восстановления игры:
 * <ul>
 *   <li>Состояние обоих физических полей</li>
 *   <li>Знания обоих игроков</li>
 *   <li>Позиции и состояние кораблей и мин</li>
 *   <li>Текущий ход и seed генератора</li>
 * </ul>
 *
 * <p>Формат JSON:
 * <pre>{@code
 * {
 *   "seed": 42,
 *   "round": 5,
 *   "currentPlayer": "Игрок",
 *   "humanBoard": [[...], ...],
 *   "botBoard": [[...], ...],
 *   "humanKnowledge": [[...], ...],
 *   "botKnowledge": [[...], ...],
 *   "humanShips": [{"type": "BATTLESHIP", "cells": [[0,0],[0,1],[0,2],[0,3]], "hitCells": [[0,1]]}],
 *   "humanMines": [[5,5], [7,7], [9,9]],
 *   "botShips": [...],
 *   "botMines": [...]
 * }
 * }</pre>
 */
public final class GameSnapshot {
    private long seed;
    private int round;
    private String currentPlayer;

    private String[][] humanBoard;
    private String[][] botBoard;
    private String[][] humanKnowledge;
    private String[][] botKnowledge;

    private List<ShipData> humanShips;
    private List<int[]> humanMines;
    private List<int[]> humanExplodedMines;
    private List<int[]> humanRevealedMines;

    private List<ShipData> botShips;
    private List<int[]> botMines;
    private List<int[]> botExplodedMines;
    private List<int[]> botRevealedMines;

    public GameSnapshot() {}

    /**
     * Создаёт снимок из состояния игры.
     *
     * @param seed          зерно генератора
     * @param round         номер текущего раунда
     * @param currentPlayer имя игрока, чей сейчас ход
     * @param human         игрок-человек
     * @param bot           игрок-бот
     * @return снимок состояния
     */
    public static GameSnapshot fromGame(long seed, int round, String currentPlayer,
                                        Player human, Player bot) {
        GameSnapshot s = new GameSnapshot();
        s.seed = seed;
        s.round = round;
        s.currentPlayer = currentPlayer;

        s.humanBoard = boardToArray(human.board());
        s.botBoard = boardToArray(bot.board());
        s.humanKnowledge = knowledgeToArray(human.knowledge());
        s.botKnowledge = knowledgeToArray(bot.knowledge());

        s.humanShips = shipsToList(human.fleet());
        s.humanMines = minesToList(human.fleet());
        s.humanExplodedMines = explodedMinesToList(human.fleet());
        s.humanRevealedMines = revealedMinesToList(human.fleet());

        s.botShips = shipsToList(bot.fleet());
        s.botMines = minesToList(bot.fleet());
        s.botExplodedMines = explodedMinesToList(bot.fleet());
        s.botRevealedMines = revealedMinesToList(bot.fleet());

        return s;
    }

    /**
     * Восстанавливает игроков из снимка.
     *
     * @return массив из двух игроков [human, bot]
     */
    public Player[] toPlayers() {
        Player human = new Player("Игрок",
                fleetFromData(humanShips, humanMines, humanExplodedMines, humanRevealedMines),
                boardFromArray(humanBoard),
                knowledgeFromArray(humanKnowledge));

        Player bot = new Player("Бот",
                fleetFromData(botShips, botMines, botExplodedMines, botRevealedMines),
                boardFromArray(botBoard),
                knowledgeFromArray(botKnowledge));

        return new Player[]{human, bot};
    }

    private static List<int[]> explodedMinesToList(Fleet fleet) {
        // Нужно добавить метод getExplodedMines() в Fleet
        return fleet.getExplodedMines().stream()
                .map(c -> new int[]{c.row(), c.col()})
                .toList();
    }

    private static List<int[]> revealedMinesToList(Fleet fleet) {
        // Нужно добавить метод getRevealedMines() в Fleet
        return fleet.getRevealedMines().stream()
                .map(c -> new int[]{c.row(), c.col()})
                .toList();
    }

    private static Fleet fleetFromData(List<ShipData> shipsData, List<int[]> minesData,
                                       List<int[]> explodedMinesData, List<int[]> revealedMinesData) {
        List<Ship> ships = new ArrayList<>();
        if (shipsData != null) {
            for (ShipData d : shipsData) {
                List<Coordinate> cells = Arrays.stream(d.cells)
                        .map(a -> new Coordinate(a[0], a[1]))
                        .toList();
                Ship ship = new Ship(ShipType.valueOf(d.type), cells);
                if (d.hitCells != null) {
                    for (int[] hc : d.hitCells) {
                        ship.hit(new Coordinate(hc[0], hc[1]));
                    }
                }
                ships.add(ship);
            }
        }

        List<Mine> mines = new ArrayList<>();
        if (minesData != null) {
            mines = minesData.stream()
                    .map(a -> new Mine(new Coordinate(a[0], a[1])))
                    .toList();
        }

        Fleet fleet = new Fleet(ships, mines);

        // Восстанавливаем взорванные мины (если есть)
        if (explodedMinesData != null) {
            for (int[] coord : explodedMinesData) {
                fleet.explodeMine(new Coordinate(coord[0], coord[1]));
            }
        }

        // Восстанавливаем выданные мины (если есть)
        if (revealedMinesData != null) {
            for (int[] coord : revealedMinesData) {
                fleet.revealMine(new Coordinate(coord[0], coord[1]));
            }
        }

        return fleet;
    }


    /**
     * Сохраняет снимок в JSON-файл.
     *
     * @param path путь к файлу
     * @throws IOException при ошибке записи
     */
    public void save(Path path) throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String json = gson.toJson(this);
        Files.writeString(path, json);
    }

    /**
     * Загружает снимок из JSON-файла.
     *
     * @param path путь к файлу
     * @return восстановленный снимок
     * @throws IOException при ошибке чтения
     */
    public static GameSnapshot load(Path path) throws IOException {
        Gson gson = new Gson();
        String json = Files.readString(path);
        return gson.fromJson(json, GameSnapshot.class);
    }

    public long getSeed() { return seed; }
    public int getRound() { return round; }
    public String getCurrentPlayer() { return currentPlayer; }

    private static String[][] boardToArray(Board board) {
        String[][] arr = new String[Coordinate.BOARD_SIZE][Coordinate.BOARD_SIZE];
        for (int r = 0; r < Coordinate.BOARD_SIZE; r++) {
            for (int c = 0; c < Coordinate.BOARD_SIZE; c++) {
                arr[r][c] = board.getState(new Coordinate(r, c)).name();
            }
        }
        return arr;
    }

    private static String[][] knowledgeToArray(Knowledge knowledge) {
        String[][] arr = new String[Coordinate.BOARD_SIZE][Coordinate.BOARD_SIZE];
        for (int r = 0; r < Coordinate.BOARD_SIZE; r++) {
            for (int c = 0; c < Coordinate.BOARD_SIZE; c++) {
                arr[r][c] = knowledge.getState(new Coordinate(r, c)).name();
            }
        }
        return arr;
    }

    private static Board boardFromArray(String[][] arr) {
        Fleet empty = new Fleet(List.of(), List.of());
        Board board = new Board(empty);
        for (int r = 0; r < Coordinate.BOARD_SIZE; r++) {
            for (int c = 0; c < Coordinate.BOARD_SIZE; c++) {
                board.updateCell(new Coordinate(r, c), CellState.valueOf(arr[r][c]));
            }
        }
        return board;
    }

    private static Knowledge knowledgeFromArray(String[][] arr) {
        Knowledge k = new Knowledge();
        for (int r = 0; r < Coordinate.BOARD_SIZE; r++) {
            for (int c = 0; c < Coordinate.BOARD_SIZE; c++) {
                k.update(new Coordinate(r, c), CellState.valueOf(arr[r][c]));
            }
        }
        return k;
    }

    private static List<ShipData> shipsToList(Fleet fleet) {
        List<ShipData> list = new ArrayList<>();
        for (Ship ship : fleet.getShips()) {
            ShipData d = new ShipData();
            d.type = ship.getType().name();
            d.cells = ship.getCells().stream()
                    .map(c -> new int[]{c.row(), c.col()})
                    .toArray(int[][]::new);
            d.hitCells = ship.getHitCells().stream()
                    .map(c -> new int[]{c.row(), c.col()})
                    .toArray(int[][]::new);
            list.add(d);
        }
        return list;
    }

    private static List<int[]> minesToList(Fleet fleet) {
        return fleet.getMines().stream()
                .map(m -> new int[]{m.getCoord().row(), m.getCoord().col()})
                .toList();
    }

    private static Fleet fleetFromData(List<ShipData> shipsData, List<int[]> minesData) {
        List<Ship> ships = new ArrayList<>();
        for (ShipData d : shipsData) {
            List<Coordinate> cells = Arrays.stream(d.cells)
                    .map(a -> new Coordinate(a[0], a[1]))
                    .toList();
            Ship ship = new Ship(ShipType.valueOf(d.type), cells);
            for (int[] hc : d.hitCells) {
                ship.hit(new Coordinate(hc[0], hc[1]));
            }
            ships.add(ship);
        }

        List<Mine> mines = minesData.stream()
                .map(a -> new Mine(new Coordinate(a[0], a[1])))
                .toList();

        return new Fleet(ships, mines);
    }

    /**
     * Внутренний DTO для сериализации корабля.
     */
    public static class ShipData {
        public String type;
        public int[][] cells;
        public int[][] hitCells;
    }
}