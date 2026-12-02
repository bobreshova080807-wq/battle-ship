package com.university.battleship.tournament;

import com.university.battleship.event.GameEvent;
import com.university.battleship.event.ShotEvent;
import com.university.battleship.model.*;
import com.university.battleship.service.FleetGenerator;
import com.university.battleship.service.GameService;
import com.university.battleship.strategy.ShotStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Турнир между двумя стратегиями.
 *
 * <p>Проводит заданное количество партий последовательно
 * и собирает результаты. Каждая партия использует отдельный
 * {@link GameService} и {@link FleetGenerator}, но общий {@link Random}
 * (для воспроизводимости).
 *
 * <p>Имеет предохранитель от бесконечных циклов: если партия
 * не завершается за {@value #MAX_SHOTS_PER_GAME} выстрелов,
 * выбрасывается {@link IllegalStateException}.
 */
public final class Tournament {
    private final int countGame;
    private final int countMine;
    private final long seed;

    /** Максимальное количество выстрелов в одной партии (предохранитель от бесконечных циклов). */
    private static final int MAX_SHOTS_PER_GAME = 1000;

    /**
     * Создаёт турнир.
     *
     * @param countGame количество партий
     * @param countMine количество мин у каждого игрока
     * @param seed      зерно генератора случайных чисел
     */
    public Tournament(int countGame, int countMine, long seed) {
        this.countGame = countGame;
        this.countMine = countMine;
        this.seed = seed;
    }

    /**
     * Проводит одну партию.
     *
     * @param strategy1 стратегия первого игрока
     * @param strategy2 стратегия второго игрока
     * @param random    генератор случайных чисел (общий для всей партии)
     * @return результат партии
     * @throws IllegalStateException если партия не завершилась за MAX_SHOTS_PER_GAME выстрелов
     */
    private TournamentResult playGame(ShotStrategy strategy1, ShotStrategy strategy2, Random random) {
        GameService gameService = new GameService(random);
        FleetGenerator fleetGenerator = new FleetGenerator(random);

        Fleet fleet1 = fleetGenerator.generate(countMine);
        Fleet fleet2 = fleetGenerator.generate(countMine);

        Player player1 = new Player("Игрок 1", fleet1, new Board(fleet1), new Knowledge());
        Player player2 = new Player("Игрок 2", fleet2, new Board(fleet2), new Knowledge());

        Player current = player1;
        Player opponent = player2;

        ShotStrategy currentStrategy = strategy1;
        ShotStrategy opponentStrategy = strategy2;

        int player1Shots = 0;
        int player2Shots = 0;
        int allShots = 0;

        while (allShots < MAX_SHOTS_PER_GAME) {
            Coordinate shot = currentStrategy.chooseShot(current.knowledge());
            List<GameEvent> events = gameService.applyShot(current, opponent, shot);

            if (current == player1) player1Shots++;
            else player2Shots++;
            allShots++;

            String winner = gameService.checkWinner(player1, player2);
            if (winner != null) {
                String loser = winner.equals(player1.name()) ? player2.name() : player1.name();
                int winnerShots = winner.equals(player1.name()) ? player1Shots : player2Shots;
                int loserShots = winner.equals(player1.name()) ? player2Shots : player1Shots;

                return new TournamentResult(winner, loser, allShots, winnerShots, loserShots);
            }

            boolean hit = events.stream()
                    .filter(e -> e instanceof ShotEvent)
                    .map(e -> (ShotEvent) e)
                    .anyMatch(e -> {
                        ShotResult r = e.shotResult();
                        return r != ShotResult.MISS
                                && r != ShotResult.SUBMARINE_MISSED
                                && r != ShotResult.ALREADY_SHOT;
                    });

            if (!hit) {
                Player temp = current;
                current = opponent;
                opponent = temp;

                ShotStrategy tempStrategy = currentStrategy;
                currentStrategy = opponentStrategy;
                opponentStrategy = tempStrategy;
            }
        }

        throw new IllegalStateException(
                "Партия не завершилась за " + MAX_SHOTS_PER_GAME + " выстрелов. " +
                        "Возможен логический баг в механике или стратегиях."
        );
    }

    /**
     * Проводит турнир.
     *
     * @param strategy1 стратегия первого игрока
     * @param strategy2 стратегия второго игрока
     * @return статистика турнира
     */
    public TournamentStatistics run(ShotStrategy strategy1, ShotStrategy strategy2) {
        List<TournamentResult> results = new ArrayList<>();
        Random random = new Random(seed);

        for (int i = 0; i < countGame; i++) {
            TournamentResult result = playGame(strategy1, strategy2, random);
            results.add(result);
        }
        return new TournamentStatistics(results);
    }
}