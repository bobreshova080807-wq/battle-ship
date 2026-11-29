package com.university.battleship.tournament;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class TournamentStatistics {

    private final List<TournamentResult> result;

    public TournamentStatistics(List<TournamentResult> result){
        this.result = result;
    }

    public List<TournamentResult> getResults(){
        return List.copyOf(result);
    }

    public Map<String, Long> getWinCount(){
        return result.stream().collect(Collectors.groupingBy(TournamentResult::winner, Collectors.counting()));
    }

    public Map<String, Double> getAvgShotsToWin(){
        return result.stream().collect(Collectors.groupingBy(TournamentResult::winner,
                Collectors.averagingDouble(TournamentResult::winnerShots)));
    }

    public Map<String, Double> getWinnerPercentages(){
        long all = result.size();
        return getWinCount().entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey,
                entry -> (entry.getValue() * 100.0) / all));
    }

    public int getAllGames(){
        return result.size();
    }

    public double getAvgAllShots(){
        return result.stream().mapToInt(TournamentResult::countShots).average().orElse(0.0);
    }

    public void print(){
        System.out.println("Статистика турнира:");
        System.out.println("Всего партий было: " + getAllGames());
        System.out.println("Среднее число выстрелов за партию: " + String.format("%.2f", getAvgAllShots()));
        System.out.println();

        System.out.println("Победы: ");
        getWinCount().forEach((name, count) -> System.out.println(" " + name + " " + count +
                " (" + String.format("%.1f", getWinnerPercentages().get(name)) + "%)"));
        System.out.println();

        System.out.println("Среднее число выстрелов до победы: ");
        getAvgShotsToWin().forEach((name, avg) -> System.out.println(" " + name + ": " +
                String.format("%.2f", avg)));
        System.out.println();

    }
}
