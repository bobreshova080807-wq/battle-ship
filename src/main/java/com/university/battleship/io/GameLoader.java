package com.university.battleship.io;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.university.battleship.model.*;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Загрузка состояния игры из JSON.
 *
 * <p>Восстанавливает полную партию из сохранённого состояния.
 * Используется для продолжения прерванной игры или анализа позиции.
 *
 * <p>Пример использования:
 * <pre>{@code
 * GameLoader loader = new GameLoader();
 * GameState state = loader.load(new File("game.json"));
 * Player[] players = loader.restorePlayers(state);
 * }</pre>
 */
public final class GameLoader {

    private final ObjectMapper mapper;

    /**
     * Создаёт десериализатор.
     */
    public GameLoader(){
        this.mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
    }

    /**
     * Загружает состояние игры из файла.
     *
     * @param file файл с сохранённым состоянием
     * @return загруженное состояние
     * @throws IOException если произошла ошибка чтения или парсинга
     */
    public GameState load(File file) throws IOException{
        return mapper.readValue(file, GameState.class);
    }

    /**
     * Загружает состояние игры из JSON-строки.
     *
     * @param json JSON-строка
     * @return загруженное состояние
     * @throws IOException если произошла ошибка парсинга
     */
    public GameState loadFromString(String json) throws IOException{
        return mapper.readValue(json, GameState.class);
    }

    /**
     * Восстанавливает игроков из состояния игры.
     *
     * @param gameState состояние игры
     * @return массив из двух игроков [player1, player2]
     */
    public Player[] restorePlayers(GameState gameState){
        Player player1 = restorePlayer(gameState.player1Name(),
                gameState.fleetState1(), gameState.knowledgeState1());
        Player player2 = restorePlayer(gameState.player2Name(),
                gameState.fleetState2(), gameState.knowledgeState2());

        return new Player[]{player1, player2};
    }

    private Player restorePlayer(String name, FleetState fleetState, KnowledgeState knowledgeState){
        Fleet fleet = resoreFleet(fleetState);
        Knowledge knowledge = restoreKnowledge(knowledgeState);
        Board board = new Board(fleet);

        return new Player(name, fleet, board, knowledge);
    }

    private Fleet resoreFleet(FleetState state){
        List<Ship> ships = state.ships().stream().map(this::restoreShip).toList();
        List<Mine> mines = state.mines().stream().map(ms -> new Mine(ms.coord(), ms.radius())).toList();

        Fleet fleet = new Fleet(ships, mines);

        for (Coordinate coord: state.revealedMines()){
            fleet.revealMine(coord);
        }
        return fleet;
    }

    private Ship restoreShip(ShipState state) {
        Ship ship = new Ship(state.type(), state.cells());
        for (Coordinate cell : state.hitCells()) {
            ship.hit(cell);
        }
        return ship;
    }

    private Knowledge restoreKnowledge(KnowledgeState state) {
        Knowledge knowledge = new Knowledge();
        for (KnowledgeState.CellEntry entry : state.cells()) {
            knowledge.update(entry.coord(), entry.state());
        }
        return knowledge;
    }

}
