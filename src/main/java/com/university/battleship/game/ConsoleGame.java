package com.university.battleship.game;

import com.university.battleship.bot.Bot;
import com.university.battleship.event.GameEvent;
import com.university.battleship.event.ShotEvent;
import com.university.battleship.model.*;
import com.university.battleship.rules.PlacementRules;
import com.university.battleship.service.FleetGenerator;
import com.university.battleship.service.GameService;

import java.util.*;

/**
 * Консольная игра "Морской бой" с ручной расстановкой флота.
 *
 * <p>Игрок сам расставляет корабли и мины, затем играет против бота.
 * Отображаются два поля: своё и противника.
 * Используются русские буквы А-К для столбцов.
 *
 * <p>Формат ввода при расстановке: "А1 Г" (координата + направление),
 * где Г — горизонтально, В — вертикально.
 *
 * <p>Формат ввода при выстреле: "А5" (координата).
 *
 * <p>Для выхода из игры введите "exit".
 */
public final class ConsoleGame {

    private static final int MINE_COUNT = 3;

    private final GameService gameService;
    private final Player human;
    private final Player bot;
    private final Bot botPlayer;
    private final Scanner scanner;
    private Fleet humanFleet;
    private Board humanBoard;

    /**
     * Создаёт новую игру с ручной расстановкой флота.
     *
     * @param seed зерно генератора случайных чисел
     * @param bot  бот-противник
     */
    public ConsoleGame(long seed, Bot bot) {
        Random random = new Random(seed);
        this.gameService = new GameService(random);
        this.scanner = new Scanner(System.in);
        this.botPlayer = bot;

        // Генерируем флот бота автоматически
        FleetGenerator generator = new FleetGenerator(random);
        Fleet botFleet = generator.generate(MINE_COUNT);
        this.bot = new Player("Бот", botFleet, new Board(botFleet), new Knowledge());

        // Ручная расстановка флота игрока
        System.out.println("══════════════════════════════════════════════════");
        System.out.println("         МОРСКОЙ БОЙ — РАССТАНОВКА ФЛОТА");
        System.out.println("══════════════════════════════════════════════════");
        System.out.println();
        System.out.println("Противник: " + bot.getBotName() + " — " + bot.getDescription());
        System.out.println();
        System.out.println("Правила расстановки:");
        System.out.println("  • Корабли не могут касаться друг друга (включая диагонали)");
        System.out.println("  • Подлодки могут касаться других кораблей");
        System.out.println("  • Тральщик не должен касаться кораблей, мин и других тральщиков");
        System.out.println("  • Формат ввода: А1 Г (координата + направление)");
        System.out.println("  • Г — горизонтально, В — вертикально");
        System.out.println("  • Для выхода введите 'exit'");
        System.out.println();

        setupHumanFleet(random);

        this.human = new Player("Игрок", humanFleet, humanBoard, new Knowledge());

        System.out.println();
        System.out.println("══════════════════════════════════════════════════");
        System.out.println("         НАЧАЛО ИГРЫ");
        System.out.println("══════════════════════════════════════════════════");
        System.out.println();
        System.out.println("Легенда своего поля:");
        System.out.println("  ■ — корабль, S — подлодка, T — тральщик, * — мина");
        System.out.println("  X — подбит, # — потоплен, O — промах противника");
        System.out.println();
        System.out.println("Легенда поля противника:");
        System.out.println("  . — не обстреляно, O — промах, X — попадание, # — потоплен");
        System.out.println("  * — известная мина (выдана через тральщик), ! — мина взорвалась");
        System.out.println();
    }

    /**
     * Безопасно читает строку ввода, обрабатывая EOF и исключения.
     *
     * @return введённая строка или null при EOF
     */
    private String readLine() {
        try {
            String line = scanner.nextLine();
            if (line == null) {
                System.out.println("\nПолучен сигнал конца ввода (EOF). Игра завершена.");
                System.exit(0);
            }
            return line;
        } catch (NoSuchElementException e) {
            System.out.println("\nПолучен сигнал конца ввода (EOF). Игра завершена.");
            System.exit(0);
            return null;
        } catch (IllegalStateException e) {
            System.out.println("\nОшибка чтения ввода. Игра завершена.");
            System.exit(0);
            return null;
        }
    }

    /**
     * Ручная расстановка флота игрока.
     */
    private void setupHumanFleet(Random random) {
        List<Ship> ships = new ArrayList<>();
        List<Mine> mines = new ArrayList<>();

        // Размещаем корабли по типам (от больших к маленьким)
        List<ShipType> types = new ArrayList<>(List.of(ShipType.values()));
        types.sort(Comparator.comparingInt(ShipType::getSize).reversed());

        for (ShipType type : types) {
            for (int i = 0; i < type.getCount(); i++) {
                placeShipInteractive(type, i, ships);
            }
        }

        // Размещаем мины
        System.out.println();
        System.out.println("Разместите " + MINE_COUNT + " мин(ы):");
        for (int i = 0; i < MINE_COUNT; i++) {
            placeMineInteractive(i, ships, mines);
        }

        humanFleet = new Fleet(ships, mines);
        humanBoard = new Board(humanFleet);
    }

    /**
     * Интерактивное размещение одного корабля.
     */
    private void placeShipInteractive(ShipType type, int index, List<Ship> existing) {
        String ordinal = switch (type) {
            case BATTLESHIP -> "";
            case CRUISER -> " №" + (index + 1);
            case DESTROYER -> " №" + (index + 1);
            case BOAT -> " №" + (index + 1);
            case SUBMARINE -> " №" + (index + 1);
            case MINESWEEPER -> "";
        };

        System.out.println();
        BoardRenderer.printBoard(new Board(new Fleet(existing, List.of())),
                new Fleet(existing, List.of()),
                "Разместите " + type.getName() + ordinal + " (" + type.getSize() + " клетк" +
                        (type.getSize() == 1 ? "у" : type.getSize() < 5 ? "и" : "и") + "):");

        while (true) {
            if (type.getSize() == 1) {
                System.out.print("Введите координату (например, А5): ");
            } else {
                System.out.print("Введите координату начала и направление (например, А1 Г): ");
            }

            String input = readLine();
            if (input == null) {
                System.out.println("Игра завершена.");
                System.exit(0);
            }
            input = input.trim().toUpperCase();

            if (input.equals("EXIT")) {
                System.out.println("Игра завершена.");
                System.exit(0);
            }

            Coordinate coord;
            boolean horizontal = true;

            if (type.getSize() == 1) {
                coord = parseCoordinateSimple(input);
                if (coord == null) {
                    System.out.println("Неверный формат. Используйте 'А5' (А-К, 1-10).");
                    continue;
                }
            } else {
                if (input.length() < 3) {
                    System.out.println("Неверный формат. Используйте 'А1 Г' или 'А1 В'.");
                    continue;
                }

                char colChar = input.charAt(0);
                int col = BoardRenderer.letterToCol(colChar);
                if (col == -1) {
                    System.out.println("Неверная буква столбца. Используйте А, Б, В, Г, Д, Е, Ж, З, И или К.");
                    continue;
                }

                char dirChar = input.charAt(input.length() - 1);
                if (dirChar == 'Г') {
                    horizontal = true;
                } else if (dirChar == 'В') {
                    horizontal = false;
                } else {
                    System.out.println("Неверное направление. Используйте Г (горизонтально) или В (вертикально).");
                    continue;
                }

                String rowStr = input.substring(1, input.length() - 2).trim();
                int row;
                try {
                    row = Integer.parseInt(rowStr) - 1;
                } catch (NumberFormatException e) {
                    System.out.println("Неверный номер строки. Используйте число от 1 до 10.");
                    continue;
                }

                if (row < 0 || row >= Coordinate.BOARD_SIZE) {
                    System.out.println("Номер строки должен быть от 1 до 10.");
                    continue;
                }

                coord = new Coordinate(row, col);
            }

            List<Coordinate> cells = new ArrayList<>();
            boolean valid = true;
            for (int i = 0; i < type.getSize(); i++) {
                int r = horizontal ? coord.row() : coord.row() + i;
                int c = horizontal ? coord.col() + i : coord.col();
                if (r >= Coordinate.BOARD_SIZE || c >= Coordinate.BOARD_SIZE) {
                    valid = false;
                    break;
                }
                cells.add(new Coordinate(r, c));
            }

            if (!valid) {
                System.out.println("Корабль выходит за пределы поля.");
                continue;
            }

            Ship ship = new Ship(type, cells);
            if (!PlacementRules.canPlace(ship, existing)) {
                System.out.println("Нельзя разместить здесь: корабль касается другого или выходит за поле.");
                continue;
            }

            existing.add(ship);
            System.out.println("✓ " + type.getName() + " размещён на " +
                    BoardRenderer.formatCoordinate(cells.get(0)) +
                    (type.getSize() > 1 ? (horizontal ? " горизонтально" : " вертикально") : ""));
            break;
        }
    }

    /**
     * Интерактивное размещение одной мины.
     */
    private void placeMineInteractive(int index, List<Ship> ships, List<Mine> mines) {
        System.out.println();
        BoardRenderer.printBoard(new Board(new Fleet(ships, mines)),
                new Fleet(ships, mines),
                "Разместите мину №" + (index + 1) + ":");

        while (true) {
            System.out.print("Введите координату мины (например, А5): ");
            String input = readLine();
            if (input == null) {
                System.out.println("Игра завершена.");
                System.exit(0);
            }
            input = input.trim().toUpperCase();

            if (input.equals("EXIT")) {
                System.out.println("Игра завершена.");
                System.exit(0);
            }

            Coordinate coord = parseCoordinateSimple(input);
            if (coord == null) {
                System.out.println("Неверный формат. Используйте 'А5' (А-К, 1-10).");
                continue;
            }

            boolean occupied = ships.stream().anyMatch(ship -> ship.contains(coord));
            if (occupied) {
                System.out.println("Здесь уже стоит корабль.");
                continue;
            }

            boolean alreadyMine = mines.stream().anyMatch(m -> m.getCoord().equals(coord));
            if (alreadyMine) {
                System.out.println("Здесь уже есть мина.");
                continue;
            }

            mines.add(new Mine(coord));
            System.out.println("Мина размещена на " + BoardRenderer.formatCoordinate(coord));
            break;
        }
    }

    /**
     * Запускает игровой цикл.
     */
    public void play() {
        int round = 0;
        Player current = human;
        Player opponent = bot;

        while (true) {
            round++;
            System.out.println();
            BoardRenderer.printTwoBoards(
                    humanBoard, humanFleet,
                    human.knowledge(),
                    "Ваше поле:", "Поле противника:"
            );
            printStatistics();
            System.out.println("=== Раунд " + round + " (" + current.name() + ") ===");

            // Ход текущего игрока — стреляет, пока попадает
            boolean keepShooting = true;
            while (keepShooting) {
                int state;
                if (current == human) {
                    System.out.print("Ваш ход (например А5): ");
                    state = humanTurn();
                    if (state == 0) {
                        // Неверный ввод — бот НЕ стреляет, игрок вводит снова
                        continue;
                    }
                } else {
                    System.out.println("Ход бота...");
                    state = botTurnStep();
                }

                // Проверяем победу
                String winner = gameService.checkWinner(human, bot);
                if (winner != null) {
                    finish(winner);
                    return;
                }

                // Если промах — передаём ход
                if (state == 1) {
                    keepShooting = false;
                    Player temp = current;
                    current = opponent;
                    opponent = temp;
                }
                // state == 2 — попадание, продолжаем серию
            }
        }
    }

    /**
     * Ход игрока.
     *
     * @return 0 — неверный ввод (повторить), 1 — промах, 2 — попадание
     */
    private int humanTurn() {
        String input = readLine();
        if (input == null) {
            System.out.println("Игра завершена.");
            System.exit(0);
        }
        input = input.trim().toUpperCase();

        if (input.equals("EXIT")) {
            System.out.println("Игра завершена.");
            System.exit(0);
        }

        Coordinate coord = parseCoordinateSimple(input);
        if (coord == null) {
            System.out.println("Ваш ход некорректен. Введите координату вида А5 (буква А-К + число 1-10).");
            return 0;
        }

        if (human.knowledge().isShot(coord)) {
            System.out.println("Вы уже стреляли в " + BoardRenderer.formatCoordinate(coord)
                    + ". Выберите другую клетку.");
            return 0;
        }

        List<GameEvent> events = gameService.applyShot(human, bot, coord);
        for (GameEvent e : events) {
            System.out.println("  " + e.describe());
        }
        return isHit(events) ? 2 : 1;
    }

    /**
     * Ход бота.
     *
     * @return 1 — промах, 2 — попадание
     */
    private int botTurnStep() {
        Coordinate shot = botPlayer.chooseShot(bot.knowledge());
        List<GameEvent> events = gameService.applyShot(bot, human, shot);
        for (GameEvent e : events) {
            System.out.println("  " + e.describe());
        }
        return isHit(events) ? 2 : 1;
    }

    /**
     * Проверяет, было ли в списке событий хотя бы одно попадание.
     */
    private boolean isHit(List<GameEvent> events) {
        for (GameEvent e : events) {
            if (e instanceof ShotEvent shotEvent) {
                ShotResult r = shotEvent.shotResult();
                if (r == ShotResult.HIT || r == ShotResult.SUNK
                        || r == ShotResult.SUBMARINE_HIT
                        || r == ShotResult.MINESWEEPER_HIT
                        || r == ShotResult.MINE_HIT) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Выводит текущую статистику игры.
     */
    private void printStatistics() {
        System.out.println("────────────────────────────────────────");
        System.out.println("У вас осталось кораблей: " + human.fleet().getAliveShipsCount()
                + "/" + human.fleet().getShips().size());
        System.out.println("У вас осталось мин: " + human.fleet().getActiveMinesCount()
                + "/" + human.fleet().getMines().size());
        System.out.println("Кораблей противника осталось: " + bot.fleet().getAliveShipsCount()
                + "/" + bot.fleet().getShips().size());
        System.out.println("────────────────────────────────────────");
    }

    /**
     * Завершает игру и выводит финальные результаты.
     */
    private void finish(String winner) {
        System.out.println();
        BoardRenderer.printTwoBoards(
                humanBoard, humanFleet,
                human.knowledge(),
                "Ваше поле:", "Поле противника:"
        );
        printStatistics();
        System.out.println("══════════════════════════════════════════════════");
        System.out.println(winner.equals(human.name())
                ? "ПОБЕДА! Вы потопили все корабли бота!"
                : "ПОРАЖЕНИЕ! Бот потопил все ваши корабли.");
        System.out.println("══════════════════════════════════════════════════");
    }

    /**
     * Парсит простую координату (формат "А5").
     */
    private Coordinate parseCoordinateSimple(String input) {
        if (input.length() < 2) return null;

        char colChar = input.charAt(0);
        String rowStr = input.substring(1);

        int col = BoardRenderer.letterToCol(colChar);
        if (col == -1) return null;

        int row;
        try {
            row = Integer.parseInt(rowStr) - 1;
        } catch (NumberFormatException e) {
            return null;
        }

        if (row < 0 || row >= Coordinate.BOARD_SIZE) return null;
        return new Coordinate(row, col);
    }
}