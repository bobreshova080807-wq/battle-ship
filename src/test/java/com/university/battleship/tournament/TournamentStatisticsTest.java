package com.university.battleship.tournament;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты статистики турнира.
 */
class TournamentStatisticsTest {

    @Test
    void statistics_calculatesWinCounts() {
        List<TournamentResult> results = List.of(
                new TournamentResult("A", "B", 100, 60, 40),
                new TournamentResult("A", "B", 120, 70, 50),
                new TournamentResult("B", "A", 90, 50, 40)
        );

        TournamentStatistics stats = new TournamentStatistics(results);

        assertEquals(2L, stats.getWinCount().get("A"));
        assertEquals(1L, stats.getWinCount().get("B"));
    }

    @Test
    void statistics_calculatesWinPercentages() {
        List<TournamentResult> results = List.of(
                new TournamentResult("A", "B", 100, 60, 40),
                new TournamentResult("A", "B", 120, 70, 50),
                new TournamentResult("B", "A", 90, 50, 40)
        );

        TournamentStatistics stats = new TournamentStatistics(results);

        assertEquals(66.67, stats.getWinPercentages().get("A"), 0.01);
        assertEquals(33.33, stats.getWinPercentages().get("B"), 0.01);
    }

    @Test
    void statistics_calculatesAverageShots() {
        List<TournamentResult> results = List.of(
                new TournamentResult("A", "B", 100, 60, 40),
                new TournamentResult("A", "B", 120, 70, 50)
        );

        TournamentStatistics stats = new TournamentStatistics(results);

        assertEquals(110.0, stats.getAvgAllShots(), 0.01);
    }

    @Test
    void statistics_emptyList_returnsZero() {
        TournamentStatistics stats = new TournamentStatistics(List.of());

        assertEquals(0, stats.getAllGames());
        assertEquals(0.0, stats.getAvgAllShots(), 0.01);
        assertTrue(stats.getWinCount().isEmpty());
    }

    @Test
    void statistics_protectsInternalList() {
        List<TournamentResult> results = List.of(
                new TournamentResult("A", "B", 100, 60, 40)
        );

        TournamentStatistics stats = new TournamentStatistics(results);

        List<TournamentResult> returned = stats.getResults();
        assertThrows(UnsupportedOperationException.class, () ->
                returned.add(new TournamentResult("B", "A", 50, 30, 20))
        );

        assertEquals(1, stats.getAllGames());
    }

    @Test
    void statistics_protectsAgainstExternalListMutation() {
        List<TournamentResult> mutableResults = new ArrayList<>();
        mutableResults.add(new TournamentResult("A", "B", 100, 60, 40));

        TournamentStatistics stats = new TournamentStatistics(mutableResults);

        mutableResults.add(new TournamentResult("B", "A", 50, 30, 20));

        assertEquals(1, stats.getAllGames());
    }
}