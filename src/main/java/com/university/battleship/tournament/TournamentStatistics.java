package com.university.battleship.tournament;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Статистика турнира.
 *
 * <p>Анализирует результаты партий и вычисляет:
 * <ul>
 *   <li>Количество побед каждого игрока</li>
 *   <li>Среднее количество выстрелов до победы</li>
 *   <li>Процент побед</li>
 *   <li>Среднее количество выстрелов по всем партиям</li>
 * </ul>
 *
 * <p>Все вычисления кэшируются в конструкторе, поэтому повторные
 * вызовы геттеров и {@link #print()} не пересчитывают данные.
 */
public final class TournamentStatistics {

    private final List<TournamentResult> results;

    private final Map<String, Long> winCount;
    private final Map<String, Double> avgShotsToWin;
    private final Map<String, Double> winPercentages;
    private final double avgAllShots;

    /**
     * Создаёт статистику на основе списка результатов.
     * Все вычисления выполняются один раз в конструкторе.
     *
     * @param results результаты всех партий турнира
     */
    public TournamentStatistics(List<TournamentResult> results) {
        this.results = new ArrayList<>(results);
        this.winCount = this.results.stream()
                .collect(Collectors.groupingBy(TournamentResult::winner, Collectors.counting()));
        this.avgShotsToWin = this.results.stream()
                .collect(Collectors.groupingBy(TournamentResult::winner,
                        Collectors.averagingInt(TournamentResult::winnerShots)));
        long total = this.results.size();
        this.winPercentages = total == 0
                ? Map.of()
                : winCount.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> (e.getValue() * 100.0) / total));

        this.avgAllShots = this.results.stream()
                .mapToInt(TournamentResult::countShots)
                .average()
                .orElse(0.0);
    }

    /**
     * Возвращает защитную копию списка результатов.
     *
     * @return список результатов
     */
    public List<TournamentResult> getResults() {
        return List.copyOf(results);
    }

    /**
     * Возвращает количество побед каждого игрока.
     *
     * @return карта: имя игрока → количество побед
     */
    public Map<String, Long> getWinCount() {
        return winCount;
    }

    /**
     * Возвращает среднее количество выстрелов до победы для каждого игрока.
     *
     * @return карта: имя игрока → среднее количество выстрелов
     */
    public Map<String, Double> getAvgShotsToWin() {
        return avgShotsToWin;
    }

    /**
     * Возвращает процент побед каждого игрока.
     *
     * @return карта: имя игрока → процент побед
     */
    public Map<String, Double> getWinPercentages() {
        return winPercentages;
    }

    /**
     * Возвращает общее количество партий.
     *
     * @return количество партий
     */
    public int getAllGames() {
        return results.size();
    }

    /**
     * Возвращает среднее количество выстрелов по всем партиям.
     *
     * @return среднее количество выстрелов
     */
    public double getAvgAllShots() {
        return avgAllShots;
    }

    /**
     * Выводит статистику турнира в консоль.
     */
    public void print() {
        System.out.println("Статистика турнира:");
        System.out.printf("Всего партий было: %d%n", getAllGames());
        System.out.printf("Среднее число выстрелов за партию: %.2f%n", getAvgAllShots());
        System.out.println();

        System.out.println("Победы:");
        Map<String, Double> percentages = getWinPercentages();
        getWinCount().forEach((name, count) ->
                System.out.printf("  %s %d (%.1f%%)%n", name, count, percentages.get(name)));
        System.out.println();

        System.out.println("Среднее число выстрелов до победы:");
        getAvgShotsToWin().forEach((name, avg) ->
                System.out.printf("  %s: %.2f%n", name, avg));
        System.out.println();
    }
}