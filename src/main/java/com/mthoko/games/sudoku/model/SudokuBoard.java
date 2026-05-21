package com.mthoko.games.sudoku.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Stack;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Getter
@Setter
@AllArgsConstructor
public class SudokuBoard implements Cloneable {

    private final Stack<Action> actions = new Stack<>();

    private final List<Cell> cells;

    private transient boolean isSolved;

    public List<Cell> getRow(final int rowNumber) {
        return getCells().stream()
                .filter(cell -> cell.getRow() == rowNumber)
                .collect(Collectors.toList());
    }

    public List<Cell> getColumn(final int colNumber) {
        return getCells().stream()
                .filter(cell -> cell.getColumn() == colNumber)
                .collect(Collectors.toList());
    }

    public List<Cell> getGrid(final int gridNumber) {
        return getCells().stream().filter(cell -> cell.getGrid() == gridNumber).toList();
    }

    public Cell getCellAt(int row, int col) {
        return getRow(row).get(col);
    }

    public static String getStyledLine(int length, String style) {
        return IntStream
                .range(0, length).mapToObj(value -> style)
                .collect(Collectors.joining());
    }

    private String getRowString(int rowNumber, String splitter, String blankPlaceHolder) {
        StringBuilder stringBuilder = new StringBuilder();
        int colNumber = 0;
        stringBuilder.append(splitter);
        for (int k = 0; k < 3; k++) {
            for (int l = 0; l < 3; l++) {
                Cell cell = getCellAt(rowNumber, colNumber++);
                stringBuilder
                        .append(cell.isFilled() ? cell.getValue() : blankPlaceHolder)
                        .append(" ");
            }
            stringBuilder.append(splitter);
        }
        stringBuilder.append("\n");
        return stringBuilder.toString();
    }

    @Override
    public String toString() {
        int rowNumber = 0;
        String vertGridSeparator = getStyledLine(25, "_")
                .concat("\n");
        StringBuilder stringBuilder = new StringBuilder(vertGridSeparator);
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                stringBuilder.append(getRowString(rowNumber, "| ", " "));
                rowNumber++;
            }
            stringBuilder.append(vertGridSeparator);
        }
        return stringBuilder.toString();
    }

    @Override
    public SudokuBoard clone() {
        SudokuBoard board = new SudokuBoard(cells.stream().map(Cell::clone).toList(), isSolved);
        board.getActions().addAll(actions.stream().map(Action::clone).toList());
        return board;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof SudokuBoard board && board.actions.size() == actions.size()
            && board.cells.size() == cells.size()) {
            for (int i = 0; i < 9 * 9; i++) {
                if (!board.getCells().get(i).equals(cells.get(i))) {
                    return false;
                }
            }
            return board.actions.containsAll(actions)
                   && actions.containsAll(board.actions);
        }
        return false;
    }
}