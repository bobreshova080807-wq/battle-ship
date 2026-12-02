package com.university.battleship.io;

import com.university.battleship.model.Player;

/**
 * Состояние игры для сохранения в JSON.
 *
 * <p>Содержит всю информацию, необходимую для восстановления партии:
 * <ul>
 *   <li>Имена обоих игроков</li>
 *   <li>Состояние флотов (корабли, мины, выданные мины)</li>
 *   <li>Карты знаний обоих игроков</li>
 *   <li>Зерно генератора случайных чисел</li>
 *   <li>Количество сделанных выстрелов</li>
 * </ul>
 *
 * <p>Используется классом {@link GameSaver} для сериализации
 * и {@link GameLoader} для десериализации.
 *
 * @param player1Name       имя первого игрока
 * @param player2Name       имя второго игрока
 * @param fleetState1       состояние флота первого игрока
 * @param fleetState2       состояние флота второго игрока
 * @param knowledgeState1   карта знаний первого игрока
 * @param knowledgeState2   карта знаний второго игрока
 * @param randomSeed        зерно генератора случайных чисел
 * @param countShots        общее количество выстрелов
 */
public record GameState(
        String player1Name,
        String player2Name,
        FleetState fleetState1,
        FleetState fleetState2,
        KnowledgeState knowledgeState1,
        KnowledgeState knowledgeState2,
        long randomSeed,
        int countShots
) {
    /**
     * Создаёт состояние игры из текущей партии.
     *
     * @param player1    первый игрок
     * @param player2    второй игрок
     * @param randomSeed зерно генератора случайных чисел
     * @param countShots количество сделанных выстрелов
     * @return состояние игры для сохранения
     */
    public static GameState fromGame(Player player1, Player player2,
                                     long randomSeed, int countShots){
        return new GameState(player1.name(), player2.name(),
                FleetState.fromFleet(player1.fleet()), FleetState.fromFleet(player2.fleet()),
                KnowledgeState.fromKnowledge(player1.knowledge()), KnowledgeState.fromKnowledge(player2.knowledge()),
                randomSeed, countShots);
    }
}
