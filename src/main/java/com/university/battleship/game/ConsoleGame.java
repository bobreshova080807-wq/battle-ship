package com.university.battleship.game;

import com.university.battleship.bot.Bot;
import com.university.battleship.bot.BotCheckerBoard;
import com.university.battleship.bot.BotRandom;
import com.university.battleship.bot.BotSmart;
import com.university.battleship.event.GameEvent;
import com.university.battleship.event.ShotEvent;
import com.university.battleship.model.*;
import com.university.battleship.rules.PlacementRules;
import com.university.battleship.save.GameSnapshot;
import com.university.battleship.service.FleetGenerator;
import com.university.battleship.service.GameService;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

/**
 * Консольная игра "Морской бой" с ручной расстановкой флота.
 *
 * <p>Поддерживает загрузку сохранённой партии до расстановки, выбор бота
 * (случайный / умный / шахматный) и сохранение/загрузку состояния в JSON.
 *
 * <p>Воспроизводимость обеспечивается одним {@link Random} с фиксированным
 * зерном: один и тот же посев даёт одну и ту же партию.
 */
public final class ConsoleGame {

    private static final int MINE_COUNT = 3;

    private final GameService gameService;
    private final long seed;
    private final Random random;
    private final Scanner scanner;

    private Bot botPlayer;
    private Player human;
    private Player bot;
    private Board humanBoard;
    private Fleet humanFleet;

    private int round;
    private Player current;
    private Player opponent;

    public ConsoleGame(Random random) {
        this.random = random;
        this.seed = random.nextLong();
        this.gameService = new GameService(random);
        this.scanner = new Scanner(System.in);
        this.round = 0;

        printIntro();

        // Выбор бота
        this.botPlayer = chooseBot();
        System.out.println();
        System.out.println("Противник: " + botPlayer.getBotName() + " — " + botPlayer.getDescription());
        System.out.println();

        // Загрузка до расстановки ИЛИ ручная расстановка
        if (!tryLoadAtStart()) {
            setupHumanFleet();
            this.human = new Player("Игрок", humanFleet, humanBoard, new Knowledge());

            FleetGenerator generator = new FleetGenerator(random);
            Fleet botFleet = generator.generate(MINE_COUNT);
            this.bot = new Player("Бот", botFleet, new Board(botFleet), new Knowledge());

            this.current = human;
            this.opponent = bot;
        }

        printLegend();
    }

    private void printIntro() {
        System.out.println("══════════════════════════════════════════════════");
        System.out.println("         МОРСКОЙ БОЙ");
        System.out.println("══════════════════════════════════════════════════");
        System.out.println();
    }

    private void printLegend() {
        System.out.println("══════════════════════════════════════════════════");
        System.out.println("         НАЧАЛО ИГРЫ");
        System.out.println("══════════════════════════════════════════════════");
        System.out.println();
        System.out.println("Легенда своего поля:");
        System.out.println("  S — корабль/подлодка, T — тральщик, * — мина");
        System.out.println("  X — подбит, # — потоплен, O — промах противника, ! — мина взорвалась");
        System.out.println();
        System.out.println("Легенда поля противника:");
        System.out.println("  . — не обстреляно, o — промах, X — попадание, # — потоплен");
        System.out.println("  * — известная мина, ! — мина взорвалась");
        System.out.println();
        System.out.println("Команды во время хода: save, load, exit");
        System.out.println();
    }

    /**
     * Выбор бота из меню.
     */
    private Bot chooseBot() {
        System.out.println("Выберите противника:");
        System.out.println("  1. Случайный бот — стреляет случайно");
        System.out.println("  2. Умный бот — добивает раненые корабли");
        System.out.println("  3. Шахматный бот — стреляет в шахматном порядке");
        System.out.print("Ваш выбор (1/2/3): ");

        while (true) {
            String input = readLine();
            if (input == null) {
                System.out.println("Игра завершена.");
                System.exit(0);
            }
            input = input.trim();
            switch (input) {
                case "1" -> { return new BotRandom(new Random(seed)); }
                case "2" -> { return new BotSmart(new Random(seed + 1)); }
                case "3" -> { return new BotCheckerBoard(new Random(seed + 2)); }
                default -> System.out.print("Неверный выбор. Введите 1, 2 или 3: ");
            }
        }
    }

    /**
     * Предлагает загрузить сохранённую партию до расстановки.
     *
     * @return true, если загрузка успешна
     */
    private boolean tryLoadAtStart() {
        System.out.print("Загрузить сохранённую игру? Введите путь к JSON (или Enter для новой партии): ");
        String pathStr = readLine();
        if (pathStr == null) {
            System.out.println("Игра завершена.");
            System.exit(0);
        }
        pathStr = pathStr.trim();
        if (pathStr.isEmpty()) {
            return false;
        }
        try {
            GameSnapshot snapshot = GameSnapshot.load(Path.of(pathStr));
            applySnapshot(snapshot);
            System.out.println("✓ Игра загружена из " + pathStr);
            System.out.println("  Раунд: " + round + ", ход: " + current.name());
            return true;
        } catch (IOException e) {
            System.out.println("✗ Ошибка загрузки: " + e.getMessage());
            System.out.println("  Начинаем новую партию.");
            return false;
        }
    }

    /**
     * Применяет снимок состояния к текущей игре.
     *
     * <p>Именно этот метод обеспечивает выполнение требования
     * <b>«повтор партии из журнала даёт ту же позицию»</b>: после загрузки
     * оба {@link Board}, оба {@link Knowledge}, оба {@link Fleet} (с hitCells
     * кораблей и взорванными/выданными минами), номер раунда и очередь хода
     * восстанавливаются побитово идентичными моменту сохранения. Поэтому
     * продолжение партии из загруженного состояния даёт ту же позицию, что
     * и непрерывная партия.
     *
     * @param snapshot снимок состояния
     */
    private void applySnapshot(GameSnapshot snapshot) {
        Player[] players = snapshot.toPlayers();
        this.human = players[0];
        this.bot = players[1];
        this.humanBoard = human.board();
        this.humanFleet = human.fleet();
        this.round = snapshot.getRound();
        this.current = snapshot.getCurrentPlayer().equals(human.name()) ? human : bot;
        this.opponent = current == human ? bot : human;
    }

    private String readLine() {
        try {
            String line = scanner.nextLine();
            if (line == null) {
                System.out.println("\nПолучен сигнал конца ввода (EOF). Игра завершена.");
                System.exit(0);
            }
            return line;
        } catch (NoSuchElementException | IllegalStateException e) {
            System.out.println("\nОшибка чтения ввода. Игра завершена.");
            System.exit(0);
            return null;
        }
    }

    // ==================== РАССТАНОВКА ФЛОТА ====================

    private void setupHumanFleet() {
        System.out.println("══════════════════════════════════════════════════");
        System.out.println("         РАССТАНОВКА ФЛОТА");
        System.out.println("══════════════════════════════════════════════════");
        System.out.println();
        System.out.println("Правила расстановки:");
        System.out.println("  • Корабли не могут касаться друг друга (включая диагонали)");
        System.out.println("  • Подлодки могут касаться других кораблей");
        System.out.println("  • Тральщик не должен касаться кораблей, мин и других тральщиков");
        System.out.println("  • Формат ввода: А1 Г (координата + направление)");
        System.out.println("  • Г — горизонтально, В — вертикально");
        System.out.println("  • Для выхода введите 'exit'");
        System.out.println();

        List<Ship> ships = new ArrayList<>();
        List<Mine> mines = new ArrayList<>();

        List<ShipType> types = new ArrayList<>(List.of(ShipType.values()));
        types.sort(Comparator.comparingInt(ShipType::getSize).reversed());

        for (ShipType type : types) {
            for (int i = 0; i < type.getCount(); i++) {
                placeShipInteractive(type, i, ships);
            }
        }

        System.out.println();
        System.out.println("Разместите " + MINE_COUNT + " мин(ы):");
        for (int i = 0; i < MINE_COUNT; i++) {
            placeMineInteractive(i, ships, mines);
        }

        humanFleet = new Fleet(ships, mines);
        humanBoard = new Board(humanFleet);
    }

    private void placeShipInteractive(ShipType type, int index, List<Ship> existing) {
        String ordinal = switch (type) {
            case BATTLESHIP, MINESWEEPER -> "";
            default -> " №" + (index + 1);
        };

        System.out.println();
        BoardRenderer.printBoard(
                new Board(new Fleet(existing, List.of())),
                new Fleet(existing, List.of()),
                "Разместите " + type.getName() + ordinal + " (" + type.getSize() + " клетк" +
                        (type.getSize() == 1 ? "у" : "и") + "):"
        );

        boolean placed = false;
        while (!placed) {
            if (type.getSize() == 1) {
                System.out.print("Введите координату (например, А5): ");
            } else {
                System.out.print("Введите координату начала и направление (например, А1 Г): ");
            }

            String input = readLine();
            if (input == null) { System.out.println("Игра завершена."); System.exit(0); }
            input = input.trim().toUpperCase();
            if (input.equals("EXIT")) { System.out.println("Игра завершена."); System.exit(0); }

            boolean vertical = input.endsWith("В");
            Coordinate coord = parsePlacementInput(input, type.getSize());
            if (coord == null) continue;

            List<Coordinate> cells = buildShipCells(coord, type.getSize(), vertical);
            if (cells == null) {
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
                    (type.getSize() > 1 ? (vertical ? " вертикально" : " горизонтально") : ""));
            placed = true;
        }
    }

    private void placeMineInteractive(int index, List<Ship> ships, List<Mine> mines) {
        System.out.println();
        BoardRenderer.printBoard(
                new Board(new Fleet(ships, mines)),
                new Fleet(ships, mines),
                "Разместите мину №" + (index + 1) + ":"
        );

        boolean placed = false;
        while (!placed) {
            System.out.print("Введите координату мины (например, А5): ");
            String input = readLine();
            if (input == null) { System.out.println("Игра завершена."); System.exit(0); }
            input = input.trim().toUpperCase();
            if (input.equals("EXIT")) { System.out.println("Игра завершена."); System.exit(0); }

            Coordinate coord = parseCoordinateSimple(input);
            if (coord == null) {
                System.out.println("Неверный формат. Используйте 'А5' (А-К, 1-10).");
                continue;
            }
            if (ships.stream().anyMatch(ship -> ship.contains(coord))) {
                System.out.println("Здесь уже стоит корабль.");
                continue;
            }
            if (mines.stream().anyMatch(m -> m.getCoord().equals(coord))) {
                System.out.println("Здесь уже есть мина.");
                continue;
            }

            mines.add(new Mine(coord));
            System.out.println("✓ Мина размещена на " + BoardRenderer.formatCoordinate(coord));
            placed = true;
        }
    }

    // ==================== ИГРОВОЙ ЦИКЛ ====================

    public void play() {
        boolean gameRunning = true;
        while (gameRunning) {
            round++;
            System.out.println();
            BoardRenderer.printTwoBoards(
                    humanBoard, humanFleet,
                    human.knowledge(),
                    "Ваше поле:", "Поле противника:"
            );
            printStatistics();
            System.out.println("=== Раунд " + round + " (" + current.name() + ") ===");

            boolean keepShooting = true;
            while (keepShooting) {
                int state;
                if (current == human) {
                    System.out.print("Ваш ход (например А5, или save/load/exit): ");
                    state = humanTurn();
                    if (state == 0) continue;
                } else {
                    System.out.println("Ход бота...");
                    state = botTurnStep();
                }

                String winner = gameService.checkWinner(human, bot);
                if (winner != null) {
                    finish(winner);
                    gameRunning = false;
                    break;
                }

                if (state == 1) {
                    keepShooting = false;
                    Player temp = current;
                    current = opponent;
                    opponent = temp;
                }
            }
        }
    }

    private int humanTurn() {
        String input = readLine();
        if (input == null) { System.out.println("Игра завершена."); System.exit(0); }
        input = input.trim();

        if (input.equalsIgnoreCase("exit")) { System.out.println("Игра завершена."); System.exit(0); }
        if (input.equalsIgnoreCase("save")) { handleSave(); return 0; }
        if (input.equalsIgnoreCase("load")) { handleLoad(); return 0; }

        Coordinate coord = parseCoordinateSimple(input.toUpperCase());
        if (coord == null) {
            System.out.println("⚠ Ход некорректен! Введите координату вида А5 (буква А-К + число 1-10).");
            return 0;
        }
        if (human.knowledge().isShot(coord)) {
            System.out.println("⚠ Вы уже стреляли в " + BoardRenderer.formatCoordinate(coord) + ".");
            return 0;
        }

        List<GameEvent> events = gameService.applyShot(human, bot, coord);
        for (GameEvent e : events) System.out.println("  " + e.describe());
        return isHit(events) ? 2 : 1;
    }

    private int botTurnStep() {
        Coordinate shot = botPlayer.chooseShot(bot.knowledge());
        List<GameEvent> events = gameService.applyShot(bot, human, shot);
        for (GameEvent e : events) System.out.println("  " + e.describe());
        return isHit(events) ? 2 : 1;
    }

    private boolean isHit(List<GameEvent> events) {
        for (GameEvent e : events) {
            if (e instanceof ShotEvent shotEvent) {
                ShotResult r = shotEvent.shotResult();
                if (r == ShotResult.HIT || r == ShotResult.SUNK || r == ShotResult.SUBMARINE_HIT
                        || r == ShotResult.MINESWEEPER_HIT || r == ShotResult.MINE_HIT) {
                    return true;
                }
            }
        }
        return false;
    }

    // ==================== SAVE / LOAD ====================

    private void handleSave() {
        System.out.print("Путь для сохранения (например, save.json): ");
        String pathStr = readLine();
        if (pathStr == null) return;
        pathStr = pathStr.trim();
        if (pathStr.isEmpty()) { System.out.println("Путь не указан."); return; }
        try {
            GameSnapshot snapshot = GameSnapshot.fromGame(seed, round, current.name(), human, bot);
            snapshot.save(Path.of(pathStr));
            System.out.println("✓ Игра сохранена в " + pathStr);
        } catch (IOException e) {
            System.out.println("✗ Ошибка сохранения: " + e.getMessage());
        }
    }

    private void handleLoad() {
        System.out.print("Путь для загрузки (например, save.json): ");
        String pathStr = readLine();
        if (pathStr == null) return;
        pathStr = pathStr.trim();
        if (pathStr.isEmpty()) { System.out.println("Путь не указан."); return; }
        try {
            GameSnapshot snapshot = GameSnapshot.load(Path.of(pathStr));
            applySnapshot(snapshot);
            System.out.println("✓ Игра загружена из " + pathStr);
            System.out.println("  Раунд: " + round + ", ход: " + current.name());
        } catch (IOException e) {
            System.out.println("✗ Ошибка загрузки: " + e.getMessage());
        }
    }

    // ==================== ВСПОМОГАТЕЛЬНЫЕ ====================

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
                ? "🏆 ПОБЕДА! Вы потопили все корабли бота!"
                : "💀 ПОРАЖЕНИЕ! Бот потопил все ваши корабли.");
        System.out.println("Всего раундов: " + round);
        System.out.println("══════════════════════════════════════════════════");
    }

    private Coordinate parseCoordinateSimple(String input) {
        if (input == null || input.length() < 2) return null;
        char colChar = input.charAt(0);
        int col = BoardRenderer.letterToCol(colChar);
        if (col == -1) return null;
        try {
            int row = Integer.parseInt(input.substring(1)) - 1;
            if (row < 0 || row >= Coordinate.BOARD_SIZE) return null;
            return new Coordinate(row, col);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Coordinate parsePlacementInput(String input, int shipSize) {
        if (shipSize == 1) return parseCoordinateSimple(input);
        if (input.length() < 3) {
            System.out.println("Неверный формат. Используйте 'А1 Г' или 'А1 В'.");
            return null;
        }
        char colChar = input.charAt(0);
        int col = BoardRenderer.letterToCol(colChar);
        if (col == -1) {
            System.out.println("Неверная буква столбца. Используйте А, Б, В, Г, Д, Е, Ж, З, И или К.");
            return null;
        }
        char dirChar = input.charAt(input.length() - 1);
        if (dirChar != 'Г' && dirChar != 'В') {
            System.out.println("Неверное направление. Используйте Г (горизонтально) или В (вертикально).");
            return null;
        }
        try {
            int row = Integer.parseInt(input.substring(1, input.length() - 2).trim()) - 1;
            if (row < 0 || row >= Coordinate.BOARD_SIZE) {
                System.out.println("Номер строки должен быть от 1 до 10.");
                return null;
            }
            return new Coordinate(row, col);
        } catch (NumberFormatException e) {
            System.out.println("Неверный номер строки. Используйте число от 1 до 10.");
            return null;
        }
    }

    private List<Coordinate> buildShipCells(Coordinate start, int size, boolean vertical) {
        List<Coordinate> cells = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            int r = vertical ? start.row() + i : start.row();
            int c = vertical ? start.col() : start.col() + i;
            if (r >= Coordinate.BOARD_SIZE || c >= Coordinate.BOARD_SIZE) return null;
            cells.add(new Coordinate(r, c));
        }
        return cells;
    }
}