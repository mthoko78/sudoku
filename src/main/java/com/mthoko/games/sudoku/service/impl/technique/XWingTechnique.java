package com.mthoko.games.sudoku.service.impl.technique;

import com.mthoko.games.sudoku.model.Cell;
import com.mthoko.games.sudoku.model.SudokuBoard;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import static com.mthoko.games.sudoku.util.SudokuUtil.countOccurrencesOfPossibleValue;
import static com.mthoko.games.sudoku.util.SudokuUtil.getCellsByRowsAndColumns;
import static com.mthoko.games.sudoku.util.SudokuUtil.getDistinctPossibleValues;
import static com.mthoko.games.sudoku.util.SudokuUtil.getZeroIndexedCombinationsOfTwo;

@Component
public class XWingTechnique extends AbstractTechnique {

    public void applyLogic(SudokuBoard board) {
        List<List<Cell>> candidatesOfXWing = getCandidatesOfXWing(board);
        candidatesOfXWing
                .forEach(cells -> handleXWing(board, cells));
    }

    private void handleXWing(SudokuBoard board, List<Cell> cells) {
        Set<Integer> distinctPossibleValues = getDistinctPossibleValues(cells);
        List<List<Cell>> rows = cells.stream().map(Cell::getRow).distinct().map(board::getRow).toList();
        List<List<Cell>> cols = cells.stream().map(Cell::getColumn).distinct().map(board::getColumn).toList();
        distinctPossibleValues.forEach(value -> {
            if (rows.stream().allMatch(cells1 -> countOccurrencesOfPossibleValue(value, cells1) == 2)) {
                cols.forEach(column -> {
                    column.stream()
                            .filter(cell -> !cell.isFilled() && !cells.contains(cell) && cell.getPossibleValues().contains(value))
                            .forEach(cell -> removePossibleValue(board, cell, value));
                });
            }
            if (cols.stream().allMatch(cells1 -> countOccurrencesOfPossibleValue(value, cells1) == 2)) {
                rows.forEach(row -> {
                    row.stream()
                            .filter(cell -> !cell.isFilled() && !cells.contains(cell) && cell.getPossibleValues().contains(value))
                            .forEach(cell -> removePossibleValue(board, cell, value));
                });
            }
        });
    }

    private List<List<Cell>> getCandidatesOfXWing(SudokuBoard board) {
        List<Set<Integer>> zeroIndexedCombinationsOfTwo = getZeroIndexedCombinationsOfTwo();
        return zeroIndexedCombinationsOfTwo.stream()
                .map(rows ->
                        zeroIndexedCombinationsOfTwo.stream()
                                .map(columns -> getCellsByRowsAndColumns(board, rows, columns))
                                .filter(cells -> cells.stream().noneMatch(Cell::isFilled) && cellsAreCandidatesOfXWing(board, cells))
                                .toList())
                .reduce(new ArrayList<>(), (original, toAppend) -> {
                    original.addAll(toAppend);
                    return original;
                });
    }

    private boolean cellsAreCandidatesOfXWing(SudokuBoard board, List<Cell> cells) {
        Set<Integer> candidatePossibleValues = getDistinctPossibleValues(cells);
        if (candidatePossibleValues.size() != 2) {
            return false;
        }
        Iterator<Integer> iterator = candidatePossibleValues.iterator();
        Integer first = iterator.next();
        Integer second = iterator.next();
        List<List<Cell>> candidateRows = cells.stream().map(Cell::getRow).distinct().map(board::getRow).toList();
        List<List<Cell>> candidateCols = cells.stream().map(Cell::getColumn).distinct().map(board::getColumn).toList();
        int countFirstRow = countOccurrencesOfPossibleValue(first, candidateRows.get(0));
        int countSecondRow = countOccurrencesOfPossibleValue(first, candidateRows.get(1));
        int countFirstCol = countOccurrencesOfPossibleValue(second, candidateCols.get(0));
        int countSecondCol = countOccurrencesOfPossibleValue(second, candidateCols.get(1));

        return (countFirstRow == 2 && countSecondRow == 2) || (countFirstCol == 2 && countSecondCol == 2);
    }
}
