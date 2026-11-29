package com.university.battleship.tournament;

import com.university.battleship.strategy.ShotStrategy;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class TournamentParallel {
    private final int gameCount;
    private final int mineCount;
    private final long seed;
    private final int threadCount;

    public TournamentParallel(int gameCount, int mineCount, long seed, int threadCount){
        this.gameCount = gameCount;
        this.mineCount = mineCount;
        this.seed = seed;
        this.threadCount = threadCount;
    }

    public TournamentStatistics run(ShotStrategy strategy1, ShotStrategy strategy2) {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        try {
            List<Future<TournamentResult>> futures = IntStream.range(0, gameCount)
                    .mapToObj(i -> executor.submit(() -> {
                        Tournament game = new Tournament(1, mineCount, seed + i);
                        return game.run(strategy1, strategy2).getResults().get(0);
                    }))
                    .collect(Collectors.toList());

            List<TournamentResult> results = futures.stream()
                    .map(future -> {
                        try {
                            return future.get();
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .collect(Collectors.toList());

            return new TournamentStatistics(results);
        } finally {
            executor.shutdown();
        }
    }
}
