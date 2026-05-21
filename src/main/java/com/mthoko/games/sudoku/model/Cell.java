package com.mthoko.games.sudoku.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Set;
import java.util.TreeSet;

@Getter
@Setter
@ToString
@AllArgsConstructor
public class Cell implements Cloneable {

    private final int index;
    private final int row;
    private final int column;
    private final int grid;
    private int value;
    private Set<Integer> possibleValues;

    public boolean isFilled() {
        return value != 0;
    }

    @Override
    public Cell clone() {
        return new Cell(index, row, column, grid, value, new TreeSet<>(possibleValues));
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Cell cell) {
            return index == cell.index
                    && row == cell.row
                    && column == cell.column
                    && value == cell.value
                    && possibleValues.containsAll(cell.possibleValues)
                    && cell.possibleValues.containsAll(possibleValues);

        }
        return false;
    }
}