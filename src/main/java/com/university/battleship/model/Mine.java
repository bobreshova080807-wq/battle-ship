package com.university.battleship.model;

import java.util.Objects;

/**
 * Морская мина.
 *
 * <p>При попадании выдает координату одного случайного корабля.
 *
 * @param coord  координаты мины на поле
 * @param radius радиус
 */
public record Mine(Coordinate coord, int radius){

    /**
     * Компактный конструктор с валидацией.
     */
    public Mine{
        Objects.requireNonNull(coord, "Координаты мины не могут быть пустыми.");
        if (radius < 1){
            throw new IllegalArgumentException("Радиус взрыва должен быть больше или равен 1.");
        }
    }

    /**
     * Создаёт мину.
     *
     * @param coord координаты мины
     */
    public Mine(Coordinate coord){
        this(coord, 1);
    }

    /**
     * Возвращает координаты мины.
     *
     * @return координаты мины
     */
    public Coordinate getCoord(){
        return coord;
    }

    /**
     * Возвращает радиус мины.
     *
     * @return радиус мины
     */
    public int getRadius(){
        return radius;
    }

}
