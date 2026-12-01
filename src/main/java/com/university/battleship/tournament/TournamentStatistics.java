package com.university.battleship.tournament;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Статистика турнира.
 *
 * <p>Анализирует результаты партий и вычисляет количество побед,
 * среднее число выстрелов до победы и процент побед каждого игрока.
 * Статистика считается один раз при создании объекта и кэшируется,
 * чтобы повторные вызовы не пересчитывали данные заново.
 */
public final class TournamentStatistics {

    private final List<TournamentResult> results;

    private final Map<String, Long> winCount;
    private final Map<String, Double> avgShotsToWin;
    private final Map<String, Double> winPercentages;
    private final double avgAllShots;

    /**
     * Создаёт статистику на основе списка результатов.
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

    public List<TournamentResult> getResults() {
        return List.copyOf(results);
    }

    public Map<String, Long> getWinCount() {
        return winCount;
    }

    public Map<String, Double> getAvgShotsToWin() {
        return avgShotsToWin;
    }

    public Map<String, Double> getWinPercentages() {
        return winPercentages;
    }

    public int getAllGames() {
        return results.size();
    }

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