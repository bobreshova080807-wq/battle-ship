package com.university.battleship.tournament;

/**
 * Результат одной партии в турнире.
 *
 * @param winner      имя победителя
 * @param loser       имя проигравшего
 * @param countShots  общее количество выстрелов в партии
 * @param winnerShots выстрелы, сделанные победителем
 * @param loserShots  выстрелы, сделанные проигравшим
 */
public record TournamentResult(
        String winner,
        String loser,
        int countShots,
        int winnerShots,
        int loserShots
) {
}
