package com.university.battleship.game;

import com.university.battleship.model.*;

/**
 * Отрисовка игровых полей в консоли с границами клеток.
 *
 * <p>Использует русские буквы А-К (без Ё и Й) для столбцов.
 * Клетки отображаются с границами из Unicode-символов.
 *
 * <p>Легенда символов:
 * <ul>
 *   <li>Своё поле: ■ — корабль, S — подлодка, T — тральщик, * — мина</li>
 *   <li>Поле противника: . — не обстреляно, O — промах, X — попадание</li>
 *   <li>Потопленные: # — корабль, ⊥ — тральщик, ● — подлодка</li>
 *   <li>Мины: ! — сработавшая, * — известная (выдана тральщиком)</li>
 * </ul>
 */
public final class BoardRenderer {

    /** Русские буквы для столбцов (А-К, без Ё и Й). */
    private static final char[] COLS = {'А', 'Б', 'В', 'Г', 'Д', 'Е', 'Ж', 'З', 'И', 'К'};

    private BoardRenderer() {}


    /**
     * Возвращает индекс столбца по его букве.
     *
     * @param letter русская буква столбца (А, Б, В, Г, Д, Е, Ж, З, И, К)
     * @return индекс столбца (0-9) или -1, если буква не распознана
     */
    public static int letterToCol(char letter) {
        for (int i = 0; i < COLS.length; i++) {
            if (COLS[i] == letter) return i;
        }
        return -1;
    }

    /**
     * Форматирует координату в строку вида "А5".
     *
     * @param coord координата клетки
     * @return строковое представление координаты
     */
    public static String formatCoordinate(Coordinate coord) {
        return COLS[coord.col()] + "" + (coord.row() + 1);
    }

    /**
     * Отрисовывает два поля рядом с границами клеток.
     *
     * <p>Левое поле — физическое поле игрока (показывает все корабли и мины).
     * Правое поле — знания игрока о поле противника.
     *
     * @param humanBoard  физическое поле игрока
     * @param humanFleet  флот игрока (для определения типа кораблей)
     * @param botKnowledge знания игрока о поле бота
     * @param botFleet    флот бота (для отображения типа потопленных кораблей)
     * @param title1      заголовок левого поля
     * @param title2      заголовок правого поля
     */
    public static void printTwoBoards(Board humanBoard, Fleet humanFleet,
                                      Knowledge botKnowledge, Fleet botFleet,
                                      String title1, String title2) {
        int gap = 8;

        System.out.println(padRight(title1, 50) + title2);
        System.out.println();

        System.out.print("    ");
        for (char c : COLS) System.out.print(" " + c + "  ");
        System.out.print(" ".repeat(gap));
        System.out.print("    ");
        for (char c : COLS) System.out.print(" " + c + "  ");
        System.out.println();

        System.out.print("   ┌");
        for (int i = 0; i < 9; i++) System.out.print("───┬");
        System.out.print("───┐");
        System.out.print(" ".repeat(gap));
        System.out.print("   ┌");
        for (int i = 0; i < 9; i++) System.out.print("───┬");
        System.out.print("───┐");
        System.out.println();

        for (int r = 0; r < Coordinate.BOARD_SIZE; r++) {
            System.out.printf(" %2d│", r + 1);
            for (int c = 0; c < Coordinate.BOARD_SIZE; c++) {
                Coordinate coord = new Coordinate(r, c);
                String symbol = getHumanCellSymbol(humanBoard, humanFleet, coord);
                System.out.print(" " + symbol + " │");
            }

            System.out.print(" ".repeat(gap));

            System.out.printf(" %2d│", r + 1);
            for (int c = 0; c < Coordinate.BOARD_SIZE; c++) {
                Coordinate coord = new Coordinate(r, c);
                String symbol = getBotCellSymbol(botKnowledge, botFleet, coord);
                System.out.print(" " + symbol + " │");
            }
            System.out.println();

            if (r < Coordinate.BOARD_SIZE - 1) {
                System.out.print("   ├");
                for (int i = 0; i < 9; i++) System.out.print("───┼");
                System.out.print("───┤");
                System.out.print(" ".repeat(gap));
                System.out.print("   ├");
                for (int i = 0; i < 9; i++) System.out.print("───┼");
                System.out.print("───┤");
                System.out.println();
            }
        }

        System.out.print("   └");
        for (int i = 0; i < 9; i++) System.out.print("───┴");
        System.out.print("───┘");
        System.out.print(" ".repeat(gap));
        System.out.print("   └");
        for (int i = 0; i < 9; i++) System.out.print("───┴");
        System.out.print("───┘");
        System.out.println();
    }

    /**
     * Отрисовывает одно поле с границами (для расстановки).
     *
     * @param board  физическое поле
     * @param fleet  флот (для определения типа кораблей)
     * @param title  заголовок поля
     */
    public static void printBoard(Board board, Fleet fleet, String title) {
        System.out.println(title);
        System.out.println();

        System.out.print("    ");
        for (char c : COLS) System.out.print(" " + c + "  ");
        System.out.println();

        System.out.print("   ┌");
        for (int i = 0; i < 9; i++) System.out.print("───┬");
        System.out.print("───┐");
        System.out.println();

        for (int r = 0; r < Coordinate.BOARD_SIZE; r++) {
            System.out.printf(" %2d│", r + 1);
            for (int c = 0; c < Coordinate.BOARD_SIZE; c++) {
                Coordinate coord = new Coordinate(r, c);
                String symbol = getHumanCellSymbol(board, fleet, coord);
                System.out.print(" " + symbol + " │");
            }
            System.out.println();

            if (r < Coordinate.BOARD_SIZE - 1) {
                System.out.print("   ├");
                for (int i = 0; i < 9; i++) System.out.print("───┼");
                System.out.print("───┤");
                System.out.println();
            }
        }

        System.out.print("   └");
        for (int i = 0; i < 9; i++) System.out.print("───┴");
        System.out.print("───┘");
        System.out.println();
    }

    /**
     * Возвращает символ клетки для своего поля игрока.
     *
     * <p>Отображение:
     * <ul>
     *   <li>■ — обычный корабль (линкор, крейсер, эсминец, катер)</li>
     *   <li>S — подлодка</li>
     *   <li>T — тральщик</li>
     *   <li>* — мина</li>
     *   <li>X — подбит (попадание)</li>
     *   <li># — потоплен (обычный корабль)</li>
     *   <li>⊥ — потоплен тральщик</li>
     *   <li>● — потоплена подлодка</li>
     *   <li>O — промах противника</li>
     *   <li>! — сработавшая мина</li>
     *   <li>. — вода</li>
     * </ul>
     *
     * @param board физическое поле игрока
     * @param fleet флот игрока
     * @param coord координата клетки
     * @return символ для отображения
     */
    private static String getHumanCellSymbol(Board board, Fleet fleet, Coordinate coord) {
        CellState state = board.getState(coord);
        Ship ship = fleet.getShipAt(coord);
        Mine mine = fleet.getMineAt(coord);

        return switch (state) {
            case HIT -> "X";
            case SUNK -> {
                if (ship != null && ship.isMinesweeper()) {
                    yield "⊥";
                }
                if (ship != null && ship.isSubmarine()) {
                    yield "●";
                }
                yield "#";
            }
            case MISS -> "O";
            case MINE_EXPLODED -> "!";
            default -> {
                if (ship != null) {
                    if (ship.isSubmarine()) yield "S";
                    if (ship.isMinesweeper()) yield "T";
                    yield "■";
                }
                if (mine != null) yield "*";
                yield ".";
            }
        };
    }

    /**
     * Возвращает символ клетки для поля противника (из знаний игрока).
     *
     * <p>Для потопленных кораблей отображает тип:
     * <ul>
     *   <li>⊥ — потоплен тральщик</li>
     *   <li>● — потоплена подлодка</li>
     *   <li># — потоплен обычный корабль</li>
     *   <li>X — подбит (попадание)</li>
     *   <li>O — промах</li>
     *   <li>* — выданная мина</li>
     *   <li>! — сработавшая мина</li>
     *   <li>S — известная клетка корабля (выдана миной) </li>
     *   <li>. — вода</li>
     * </ul>
     *
     * @param knowledge знания игрока о поле противника
     * @param botFleet  флот противника (для определения типа потопленного корабля)
     * @param coord     координата клетки
     * @return символ для отображения
     */
    private static String getBotCellSymbol(Knowledge knowledge, Fleet botFleet, Coordinate coord) {
        CellState state = knowledge.getState(coord);

        if (state == CellState.SUNK && botFleet != null) {
            Ship ship = botFleet.getShipAt(coord);
            if (ship != null) {
                if (ship.isMinesweeper()) return "⊥";
                if (ship.isSubmarine()) return "●";
            }
        }

        return switch (state) {
            case WATER -> ".";
            case MISS -> "o";
            case HIT -> "X";
            case SUNK -> "#";
            case MINE_EXPLODED -> "!";
            case KNOWN_MINE -> "*";
            case KNOWN_SHIP -> "S";
            default -> ".";
        };
    }

    /**
     * Выравнивает строку по левому краю до заданной ширины.
     *
     * @param s     исходная строка
     * @param width требуемая ширина
     * @return выровненная строка
     */
    private static String padRight(String s, int width) {
        return String.format("%-" + width + "s", s);
    }
}