package com.university.battleship.service;

import com.university.battleship.model.*;
import com.university.battleship.rules.PlacementRules;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Генератор случайного флота.
 *
 * <p>Использует заданный генератор случайных чисел для воспроизводимости.
 * Один и тот же посев даёт одинаковый флот.
 *
 * <p>Корабли размещаются от больших к маленьким (линкор → катера),
 * чтобы гарантировать размещение крупных кораблей.
 */
public final class FleetGenerator {
    private final Random random;

    public FleetGenerator(Random random) {
        this.random = random;
    }

    /**
     * Генерирует случайный флот со стандартным набором кораблей и мин.
     *
     * @param mineCount количество мин для размещения
     * @return сгенерированный флот
     * @throws IllegalStateException если не удалось разместить корабль
     */
    public Fleet generate(int mineCount) {
        List<Ship> ships = new ArrayList<>();

        // Сортируем типы кораблей по убыванию размера (линкор → катера)
        List<ShipType> sortedTypes = new ArrayList<>(List.of(ShipType.values()));
        sortedTypes.sort(Comparator.comparingInt(ShipType::getSize).reversed());

        // Размещаем корабли от больших к маленьким
        for (ShipType type : sortedTypes) {
            for (int i = 0; i < type.getCount(); i++) {
                Ship ship = placeShip(type, ships);
                ships.add(ship);
            }
        }

        // Размещаем мины
        List<Mine> mines = placeRandomMines(ships, mineCount);

        return new Fleet(ships, mines);
    }

    /**
     * Размещает корабль перебором всех возможных позиций.
     * Собирает все валидные позиции и выбирает случайную.
     *
     * @param type     тип корабля
     * @param existing уже размещённые корабли
     * @return размещённый корабль
     * @throws IllegalStateException если нет валидных позиций
     */
    private Ship placeShip(ShipType type, List<Ship> existing) {
        List<List<Coordinate>> allValidPositions = new ArrayList<>();

        for (int row = 0; row < Coordinate.BOARD_SIZE; row++) {
            for (int col = 0; col < Coordinate.BOARD_SIZE; col++) {
                // Горизонтальное размещение
                if (col + type.getSize() <= Coordinate.BOARD_SIZE) {
                    List<Coordinate> horizontal = new ArrayList<>();
                    for (int i = 0; i < type.getSize(); i++) {
                        horizontal.add(new Coordinate(row, col + i));
                    }
                    Ship ship = new Ship(type, horizontal);
                    if (PlacementRules.canPlace(ship, existing)) {
                        allValidPositions.add(horizontal);
                    }
                }

                // Вертикальное размещение (только для кораблей > 1 клетки)
                if (type.getSize() > 1 && row + type.getSize() <= Coordinate.BOARD_SIZE) {
                    List<Coordinate> vertical = new ArrayList<>();
                    for (int i = 0; i < type.getSize(); i++) {
                        vertical.add(new Coordinate(row + i, col));
                    }
                    Ship ship = new Ship(type, vertical);
                    if (PlacementRules.canPlace(ship, existing)) {
                        allValidPositions.add(vertical);
                    }
                }
            }
        }

        if (allValidPositions.isEmpty()) {
            throw new IllegalStateException(
                    "Не удалось разместить корабль: " + type.getName() +
                            ". Валидных позиций: 0. Уже размещено кораблей: " + existing.size()
            );
        }

        List<Coordinate> chosen = allValidPositions.get(random.nextInt(allValidPositions.size()));
        return new Ship(type, chosen);
    }

    /**
     * Размещает мины случайным образом (не на кораблях).
     *
     * @param ships размещённые корабли
     * @param count количество мин для размещения
     * @return список размещённых мин
     */
    private List<Mine> placeRandomMines(List<Ship> ships, int count) {
        List<Mine> mines = new ArrayList<>();
        List<Coordinate> occupied = ships.stream()
                .flatMap(ship -> ship.getCells().stream())
                .toList();

        int attempts = 0;
        while (mines.size() < count && attempts < 10000) {
            int row = random.nextInt(Coordinate.BOARD_SIZE);
            int col = random.nextInt(Coordinate.BOARD_SIZE);
            Coordinate coord = new Coordinate(row, col);

            if (!occupied.contains(coord)
                    && mines.stream().noneMatch(m -> m.getCoord().equals(coord))) {
                mines.add(new Mine(coord));
            }
            attempts++;
        }

        return mines;
    }
}