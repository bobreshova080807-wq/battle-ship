package com.university.battleship.tournament;

import com.university.battleship.strategy.ShotStrategy;

import java.util.List;
import java.util.Random;
import java.util.concurrent.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Параллельный прогон турнира.
 *
 * <p>Использует пул потоков для одновременного проведения нескольких партий.
 * Каждый поток создаёт свои собственные экземпляры стратегий через фабрики,
 * чтобы избежать проблем с потокобезопасностью {@link Random}.
 *
 * <p>Вместо готовых стратегий принимает фабрики стратегий — функции,
 * которые создают стратегию из генератора случайных чисел.
 *
 * <p>Пример использования:
 * <pre>{@code
 * TournamentParallel parallel = new TournamentParallel(1000, 3, 42, 4);
 * Function<Random, ShotStrategy> factory1 = BotRandom::new;
 * Function<Random, ShotStrategy> factory2 = BotSmart::new;
 * TournamentStatistics stats = parallel.run(factory1, factory2);
 * }</pre>
 */
public final class TournamentParallel {
    private final int gameCount;
    private final int mineCount;
    private final long seed;
    private final int threadCount;

    /**
     * Создаёт параллельный турнир.
     *
     * @param gameCount   количество партий
     * @param mineCount   количество мин у каждого игрока
     * @param seed        зерно генератора случайных чисел
     * @param threadCount количество потоков
     */
    public TournamentParallel(int gameCount, int mineCount, long seed, int threadCount) {
        this.gameCount = gameCount;
        this.mineCount = mineCount;
        this.seed = seed;
        this.threadCount = threadCount;
    }

    /**
     * Проводит турнир параллельно.
     *
     * <p>Каждый поток создаёт свои собственные экземпляры стратегий
     * через фабрики, чтобы избежать проблем с потокобезопасностью.
     *
     * @param strategyFactory1 фабрика стратегии первого игрока
     * @param strategyFactory2 фабрика стратегии второго игрока
     * @return результаты турнира
     */
    public TournamentStatistics run(
            Function<Random, ShotStrategy> strategyFactory1,
            Function<Random, ShotStrategy> strategyFactory2
    ) {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        try {
            List<Future<TournamentResult>> futures = IntStream.range(0, gameCount)
                    .mapToObj(i -> executor.submit(() -> {
                        Random localRandom = new Random(seed + i);

                        ShotStrategy strategy1 = strategyFactory1.apply(localRandom);
                        ShotStrategy strategy2 = strategyFactory2.apply(localRandom);

                        Tournament game = new Tournament(1, mineCount, seed + i);
                        return game.run(strategy1, strategy2).getResults().get(0);
                    }))
                    .collect(Collectors.toList());

            List<TournamentResult> results = futures.stream()
                    .map(future -> {
                        try {
                            return future.get();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            throw new RuntimeException("Прервано во время ожидания результата", e);
                        } catch (ExecutionException e) {
                            throw new RuntimeException("Ошибка при выполнении партии", e.getCause());
                        }
                    })
                    .collect(Collectors.toList());

            return new TournamentStatistics(results);
        } finally {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(5, TimeUnit.MINUTES)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}
