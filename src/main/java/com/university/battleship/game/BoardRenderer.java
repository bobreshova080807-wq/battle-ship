package com.university.battleship.game;

import com.university.battleship.model.*;

/**
 * Отрисовка игровых полей в консоли с границами клеток.
 *
 * <p>Использует русские буквы А-К (без Ё и Й) для столбцов.
 * Клетки отображаются с границами из Unicode-символов.
 *
 * <p>Ширина сегмента клетки согласована с шириной сегмента границы:
 * <ul>
 *   <li>Шапка: "    " + " " + c + "  " = 4 + 4 = 4 символа на клетку</li>
 *   <li>Граница: "   ┌" + "───┬" = 4 + 4 = 4 символа на клетку</li>
 *   <li>Строка: " %2d│" + " " + symbol + " │" = 4 + 4 = 4 символа на клетку</li>
 * </ul>
 * Благодаря этому буквы шапки всегда стоят ровно над центром клеток,
 * независимо от того, первое поле или второе.
 */
public final class BoardRenderer {

    /** Русские буквы для столбцов (А-К, без Ё и Й). */
    private static final char[] COLS = {'А', 'Б', 'В', 'Г', 'Д', 'Е', 'Ж', 'З', 'И', 'К'};

    private BoardRenderer() {}

    public static char colToLetter(int col) {
        if (col < 0 || col >= COLS.length) {
            throw new IndexOutOfBoundsException("Недопустимый индекс столбца: " + col);
        }
        return COLS[col];
    }

    public static int letterToCol(char letter) {
        for (int i = 0; i < COLS.length; i++) {
            if (COLS[i] == letter) return i;
        }
        return -1;
    }

    public static String formatCoordinate(Coordinate coord) {
        return COLS[coord.col()] + "" + (coord.row() + 1);
    }

    /**
     * Отрисовывает два поля рядом с границами клеток.
     *
     * <p>Отступ шапки (4 пробела) совпадает с отступом границы ("   ┌"),
     * поэтому буквы обоих полей стоят ровно по центру клеток.
     */
    public static void printTwoBoards(Board humanBoard, Fleet humanFleet,
                                      Knowledge botKnowledge,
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
                String symbol = getBotCellSymbol(botKnowledge, coord);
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
            case CLEARED -> "C";
            default -> {
                if (ship != null) {
                    if (ship.isSubmarine()) yield "S";
                    if (ship.isMinesweeper()) yield "T";
                    yield "S";
                }
                if (mine != null) yield "*";
                yield ".";
            }
        };
    }

    /**
     * Возвращает символ клетки для поля противника (из знаний игрока).
     *
     * @param knowledge знания игрока о поле противника
     * @param coord координата клетки
     * @return символ для отображения
     */
    private static String getBotCellSymbol(Knowledge knowledge, Coordinate coord) {
        CellState state = knowledge.getState(coord);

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

    private static String padRight(String s, int width) {
        return String.format("%-" + width + "s", s);
    }
}