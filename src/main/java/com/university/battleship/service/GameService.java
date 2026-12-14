package com.university.battleship.service;

import com.university.battleship.event.*;
import com.university.battleship.model.*;

import java.util.*;

public final class GameService {

    private final Random random;

    public GameService(Random random) {
        this.random = random;
    }

    /**
     * Применяет выстрел игрока по полю противника.
     *
     * <p>Обновляет физическое поле жертвы, знания стреляющего и возвращает
     * список событий, произошедших в результате выстрела.
     *
     * @param shooter игрок, который стреляет
     * @param victim игрок, по которому стреляют
     * @param coord координата выстрела
     * @return список событий (попадание, промах, взрыв мины и т.д.)
     */
    public List<GameEvent> applyShot(Player shooter, Player victim, Coordinate coord) {
        List<GameEvent> events = new ArrayList<>();

        if (shooter.knowledge().isShot(coord)) {
            events.add(new ShotEvent(shooter.name(), coord, ShotResult.ALREADY_SHOT));
            return events;
        }

        Board victimBoard = victim.board();
        CellState state = victimBoard.getState(coord);

        ShotResult result;

        switch (state) {
            case WATER -> {
                result = ShotResult.MISS;
                victimBoard.updateCell(coord, CellState.MISS);
                shooter.knowledge().update(coord, CellState.MISS);
            }

            case SHIP, MINESWEEPER -> {
                Ship ship = victim.fleet().getShipAt(coord);
                if (ship == null) {
                    result = ShotResult.MISS;
                    victimBoard.updateCell(coord, CellState.MISS);
                    shooter.knowledge().update(coord, CellState.MISS);
                } else {
                    boolean sunk = ship.hit(coord);
                    if (sunk) {
                        result = ShotResult.SUNK;
                        for (Coordinate cell : ship.getCells()) {
                            victimBoard.updateCell(cell, CellState.SUNK);
                            shooter.knowledge().update(cell, CellState.SUNK);
                        }
                        events.add(new ShipSunkEvent(
                                shooter.name(), victim.name(),
                                ship.getCells(), ship.getType()
                        ));
                        if (ship.isMinesweeper()) {
                            var revealedMine = shooter.fleet().revealOneMine();
                            if (revealedMine.isPresent()) {
                                Coordinate mineCoord = revealedMine.get();
                                victim.knowledge().update(mineCoord, CellState.KNOWN_MINE);
                                events.add(new MineRevealedEvent(
                                        shooter.name(), victim.name(), mineCoord
                                ));
                            } else {
                                events.add(new MinesweeperNoMinesEvent(
                                        shooter.name(), victim.name(), coord
                                ));
                            }
                        }
                    } else {
                        result = ShotResult.HIT;
                        victimBoard.updateCell(coord, CellState.HIT);
                        shooter.knowledge().update(coord, CellState.HIT);
                    }
                }
            }

            case SUBMARINE -> {
                Ship ship = victim.fleet().getShipAt(coord);
                if (ship != null) {
                    ship.hit(coord);
                }
                victimBoard.updateCell(coord, CellState.SUNK);
                shooter.knowledge().update(coord, CellState.SUNK);

                events.add(new ShipSunkEvent(
                        shooter.name(), victim.name(),
                        List.of(coord), ShipType.SUBMARINE
                ));

                events.addAll(submarineCounterShot(victim, shooter, coord));
                result = ShotResult.SUBMARINE_HIT;
            }

            case MINE, KNOWN_MINE -> {
                result = ShotResult.MINE_HIT;
                victimBoard.updateCell(coord, CellState.MINE_EXPLODED);
                shooter.knowledge().update(coord, CellState.MINE_EXPLODED);

                var revealedCell = victim.fleet().getRandomAliveShipCell(random);
                if (revealedCell.isPresent()) {
                    Coordinate shipCell = revealedCell.get();
                    shooter.knowledge().update(shipCell, CellState.KNOWN_SHIP);
                    events.add(new ShipCellRevealedEvent(
                            shooter.name(), victim.name(), shipCell
                    ));
                }
            }

            default -> {
                result = ShotResult.MISS;
                victimBoard.updateCell(coord, CellState.MISS);
                shooter.knowledge().update(coord, CellState.MISS);
            }
        }

        events.add(new ShotEvent(shooter.name(), coord, result));
        return events;
    }

    private List<GameEvent> submarineCounterShot(Player submarineOwner, Player target, Coordinate coord) {
        List<GameEvent> events = new ArrayList<>();

        if (submarineOwner.knowledge().isShot(coord)) {
            return events;
        }

        Board targetBoard = target.board();
        CellState state = targetBoard.getState(coord);

        ShotResult result;
        switch (state) {
            case SHIP, MINESWEEPER -> {
                Ship ship = target.fleet().getShipAt(coord);
                if (ship != null) {
                    boolean sunk = ship.hit(coord);
                    if (sunk) {
                        result = ShotResult.SUNK;
                        for (Coordinate cell : ship.getCells()) {
                            targetBoard.updateCell(cell, CellState.SUNK);
                            submarineOwner.knowledge().update(cell, CellState.SUNK);
                        }
                        events.add(new ShipSunkEvent(
                                submarineOwner.name() + " (подлодка)",
                                target.name(),
                                ship.getCells(), ship.getType()
                        ));
                    } else {
                        result = ShotResult.HIT;
                        targetBoard.updateCell(coord, CellState.HIT);
                        submarineOwner.knowledge().update(coord, CellState.HIT);
                    }
                } else {
                    result = ShotResult.MISS;
                    targetBoard.updateCell(coord, CellState.MISS);
                    submarineOwner.knowledge().update(coord, CellState.MISS);
                }
            }
            case SUBMARINE -> {
                Ship ship = target.fleet().getShipAt(coord);
                if (ship != null) ship.hit(coord);
                result = ShotResult.SUNK;
                targetBoard.updateCell(coord, CellState.SUNK);
                submarineOwner.knowledge().update(coord, CellState.SUNK);
            }
            case MINE, KNOWN_MINE -> {
                result = ShotResult.MINE_HIT;
                targetBoard.updateCell(coord, CellState.MINE_EXPLODED);
                submarineOwner.knowledge().update(coord, CellState.MINE_EXPLODED);

                var revealedCell = target.fleet().getRandomAliveShipCell(random);
                if (revealedCell.isPresent()) {
                    Coordinate shipCell = revealedCell.get();
                    submarineOwner.knowledge().update(shipCell, CellState.KNOWN_SHIP);
                    events.add(new ShipCellRevealedEvent(
                            submarineOwner.name() + " (подлодка)",
                            target.name(), shipCell
                    ));
                }
            }
            default -> {
                result = ShotResult.MISS;
                targetBoard.updateCell(coord, CellState.MISS);
                submarineOwner.knowledge().update(coord, CellState.MISS);
            }
        }

        events.add(new SubmarineCounterShotEvent(
                submarineOwner.name(), target.name(), coord, result
        ));
        return events;
    }



    /**
     * Проверяет, есть ли победитель в партии.
     *
     * @param player1 первый игрок
     * @param player2 второй игрок
     * @return имя победителя или null, если никто не победил
     */
    public String checkWinner(Player player1, Player player2) {
        if (player1.isDefeated()) return player2.name();
        if (player2.isDefeated()) return player1.name();
        return null;
    }
}