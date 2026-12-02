package com.university.battleship.io;

import com.university.battleship.model.CellState;
import com.university.battleship.model.Coordinate;
import com.university.battleship.model.Knowledge;

import java.util.List;

/**
 * Состояние карты знаний игрока для сохранения в JSON.
 *
 * <p>Хранит список обстрелянных клеток с их состояниями.
 * Использует список вместо Map для упрощения сериализации.
 *
 * @param cells список записей об обстрелянных клетках
 */
public record KnowledgeState(
        List<CellEntry> cells
) {
    /**
     * Запись о клетке: координаты и состояние.
     */
    public record CellEntry(Coordinate coord, CellState state) {}

    /**
     * Создаёт состояние знаний из текущей карты игрока.
     *
     * @param knowledge карта знаний для сохранения
     * @return состояние знаний
     */
    public static KnowledgeState fromKnowledge(Knowledge knowledge) {
        List<CellEntry> entries = new java.util.ArrayList<>();
        for (int r = 0; r < Coordinate.BOARD_SIZE; r++) {
            for (int c = 0; c < Coordinate.BOARD_SIZE; c++) {
                Coordinate coord = new Coordinate(r, c);
                CellState state = knowledge.getState(coord);
                if (state != CellState.WATER) {
                    entries.add(new CellEntry(coord, state));
                }
            }
        }
        return new KnowledgeState(entries);
    }
}