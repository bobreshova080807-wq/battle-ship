package com.university.battleship.model;

import java.util.*;

/**
 * Флот игрока — набор кораблей и мин.
 *
 * <p>Хранит все корабли и мины игрока, предоставляет методы
 * для поиска кораблей и мин по координатам, проверки состояния флота.
 */
public final class Fleet{
    private final List<Ship> ships;
    private final List<Mine> mines;
    private final Set<Coordinate> revealedMines;
    private final Set<Coordinate> explodedMines = new HashSet<>();


    /**
     * Создаёт флот из списка кораблей и мин.
     *
     * @param ships список кораблей
     * @param mines список мин
     */
    public Fleet(List<Ship> ships, List<Mine> mines){
        this.ships = new ArrayList<>(ships);
        this.mines = new ArrayList<>(mines);
        this.revealedMines = new HashSet<>();
    }

    /**
     * Возвращает защитную копию списка кораблей.
     *
     * @return неизменяемый список кораблей
     */
    public List<Ship> getShips(){
        return Collections.unmodifiableList(ships);
    }

    /**
     * Возвращает защитную копию списка мин.
     *
     * @return неизменяемый список мин
     */
    public List<Mine> getMines(){
        return Collections.unmodifiableList(mines);
    }

    /**
     * Возвращает корабль, находящийся на указанной клетке, или null.
     *
     * @param coord координата для поиска
     * @return корабль на этой клетке или null
     */
    public Ship getShipAt(Coordinate coord){
        return ships.stream().filter(ships -> ships.contains(coord)).findFirst().orElse(null);
    }

    /**
     * Возвращает мину на указанной клетке, или null.
     *
     * @param coord координата для поиска
     * @return мина на этой клетке или null
     */
    public Mine getMineAt(Coordinate coord){
        return mines.stream().filter(mine -> mine.getCoord().equals(coord)).findFirst().orElse(null);
    }

    /**
     * Возвращает true, если все корабли флота потоплены.
     *
     * @return true, если все корабли потоплены
     */
    public boolean allShipsSunk(){
        return ships.stream().allMatch(Ship::isSunk);
    }

    /**
     * Возвращает количество неповреждённых (не потопленных) кораблей.
     *
     * @return количество живых кораблей
     */
    public int getAliveShipsCount(){
        return (int) ships.stream().filter(ship -> !ship.isSunk()).count();
    }

    /**
     * Возвращает общее количество клеток всех кораблей флота.
     *
     * @return суммарный размер флота в клетках
     */
    public int getAllShipCells(){
        return ships.stream().mapToInt(ships -> ships.getType().getSize()).sum();
    }

    /**
     * Возвращает количество потопленных клеток (сумма размеров потопленных кораблей).
     *
     * @return количество потопленных клеток
     */
    public int getSunkCellsCount(){
        return ships.stream().filter(Ship::isSunk).mapToInt(ship -> ship.getType().getSize()).sum();
    }

    /**
     * Помечает мину как выданную противнику.
     *
     * @param coord координаты мины
     */
    public void revealMine(Coordinate coord) {
        revealedMines.add(coord);
    }

    /**
     * Возвращает true, если мина по данной координате уже была выдана противнику.
     */
    public boolean isMineRevealed(Coordinate coord) {
        return revealedMines.contains(coord);
    }

    /**
     * Возвращает координату одной из активных (не взорванных и не выданных) мин.
     * Помечает её как выданную.
     *
     * @return координата выданной мины, или empty, если активных мин нет
     */
    public Optional<Coordinate> revealOneMine() {
        for (Mine mine : mines) {
            if (!revealedMines.contains(mine.getCoord()) && !explodedMines.contains(mine.getCoord())) {
                revealedMines.add(mine.getCoord());
                return Optional.of(mine.getCoord());
            }
        }
        return Optional.empty();
    }

    /**
     * Возвращает количество активных (не выданных) мин.
     */
    public void explodeMine(Coordinate coord) {
        explodedMines.add(coord);
    }

    /**
     * Возвращает количество активных (не взорванных и не выданных) мин.
     *
     * @return количество активных мин
     */
    public int getActiveMinesCount() {
        return (int) mines.stream()
                .filter(mine -> !revealedMines.contains(mine.getCoord())
                        && !explodedMines.contains(mine.getCoord()))
                .count();
    }

    /**
     * Проверяет, активна ли мина по данной координате.
     */
    public boolean isMineActive(Coordinate coord) {
        return !revealedMines.contains(coord) && !explodedMines.contains(coord);
    }

    public Set<Coordinate> getExplodedMines() {
        return Collections.unmodifiableSet(explodedMines);
    }

    public Set<Coordinate> getRevealedMines() {
        return Collections.unmodifiableSet(revealedMines);
    }

    /**
     * Возвращает случайную клетку живого корабля (не субмарина, не тральщик).
     * Используется миной при попадании для выдачи координаты корабля.
     *
     * @param random генератор случайных чисел
     * @return координата клетки корабля или пустой Optional, если все корабли убиты
     */
    public Optional<Coordinate> getRandomAliveShipCell(Random random) {
        List<Coordinate> candidates = new ArrayList<>();
        for (Ship ship : ships) {
            if (ship.isSunk() || ship.isSubmarine() || ship.isMinesweeper()) continue;
            for (Coordinate cell : ship.getCells()) {
                if (!candidates.contains(cell)) {
                    candidates.add(cell);
                }
            }
        }
        if (candidates.isEmpty()) return Optional.empty();
        return Optional.of(candidates.get(random.nextInt(candidates.size())));
    }


}
