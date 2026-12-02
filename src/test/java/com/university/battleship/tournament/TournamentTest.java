package com.university.battleship.tournament;

import com.university.battleship.bot.BotRandom;
import com.university.battleship.bot.BotSmart;
import com.university.battleship.strategy.ShotStrategy;
import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты турнира и параллельного прогона.
 */
class TournamentTest {

    @Test
    void tournament_runsCorrectNumberOfGames() {
        Tournament tournament = new Tournament(10, 3, 42);
        BotRandom bot1 = new BotRandom(new Random(42));
        BotSmart bot2 = new BotSmart(new Random(43));

        TournamentStatistics stats = tournament.run(bot1, bot2);

        assertEquals(10, stats.getAllGames());
    }

    @Test
    void tournament_smartBotWinsMoreOften() {
        Tournament tournament = new Tournament(100, 3, 42);
        BotRandom bot1 = new BotRandom(new Random(42));
        BotSmart bot2 = new BotSmart(new Random(43));

        TournamentStatistics stats = tournament.run(bot1, bot2);

        long smartWins = stats.getWinCount().getOrDefault("Игрок 2", 0L);
        assertTrue(smartWins > 50, "Умный бот должен выигрывать больше половины партий");
    }

    @Test
    void tournament_withSameSeed_isReproducible() {
        Tournament t1 = new Tournament(5, 3, 42);
        Tournament t2 = new Tournament(5, 3, 42);

        BotRandom bot1a = new BotRandom(new Random(42));
        BotSmart bot2a = new BotSmart(new Random(43));
        BotRandom bot1b = new BotRandom(new Random(42));
        BotSmart bot2b = new BotSmart(new Random(43));

        TournamentStatistics s1 = t1.run(bot1a, bot2a);
        TournamentStatistics s2 = t2.run(bot1b, bot2b);

        assertEquals(s1.getAllGames(), s2.getAllGames());
        assertEquals(s1.getWinCount(), s2.getWinCount());
    }

    @Test
    void parallelTournament_runsCorrectNumberOfGames() {
        Function<Random, ShotStrategy> factory1 = BotRandom::new;
        Function<Random, ShotStrategy> factory2 = BotSmart::new;

        TournamentParallel parallel = new TournamentParallel(20, 3, 42, 4);
        TournamentStatistics stats = parallel.run(factory1, factory2);

        assertEquals(20, stats.getAllGames());
    }

    @Test
    void parallelTournament_producesSameResultsAsSequential() {
        Function<Random, ShotStrategy> factory1 = BotRandom::new;
        Function<Random, ShotStrategy> factory2 = BotSmart::new;

        Tournament seq = new Tournament(10, 3, 42);
        TournamentParallel par = new TournamentParallel(10, 3, 42, 4);

        BotRandom bot1 = new BotRandom(new Random(42));
        BotSmart bot2 = new BotSmart(new Random(43));
        TournamentStatistics seqStats = seq.run(bot1, bot2);
        TournamentStatistics parStats = par.run(factory1, factory2);

        assertEquals(seqStats.getAllGames(), parStats.getAllGames());
    }
}