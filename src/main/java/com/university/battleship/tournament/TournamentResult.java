package com.university.battleship.tournament;

public record TournamentResult(
        String winner,
        String loser,
        int countShots,
        int winnerShots,
        int loserShots
) {
}
